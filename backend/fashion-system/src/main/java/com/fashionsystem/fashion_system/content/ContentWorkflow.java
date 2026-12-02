package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.content.ContentDtos.Actions;
import com.fashionsystem.fashion_system.content.ContentDtos.Workflow;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.filestorage.StorageService;
import com.fashionsystem.fashion_system.util.DbTimes;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;

/**
 * Quy trình duyệt dùng chung cho banner và giao diện mùa lễ hội: Nháp → Chờ duyệt → Đã duyệt / Bị từ chối.
 * Người có quyền duyệt được duyệt thẳng từ Nháp. Gỡ nội dung đã duyệt đưa về Nháp để sửa.
 * Giai đoạn (sắp chạy / đang chạy / đã kết thúc) của nội dung đã duyệt tính từ thời gian, không lưu.
 * Người gọi mở transaction; mọi thao tác ghi khóa dòng trước khi kiểm tra trạng thái.
 */
@Slf4j
@Component
@RequiredArgsConstructor
class ContentWorkflow {
    static final String DRAFT = "DRAFT";
    static final String PENDING = "PENDING_APPROVAL";
    static final String APPROVED = "APPROVED";
    static final String REJECTED = "REJECTED";
    static final Set<String> STATUSES = Set.of(DRAFT, PENDING, APPROVED, REJECTED);
    static final Set<String> PHASES = Set.of("UPCOMING", "RUNNING", "ENDED");
    private static final Set<String> EDITABLE = Set.of(DRAFT, REJECTED);
    /** Link nội bộ bắt đầu bằng "/" (không phải "//") hoặc https — khớp ràng buộc CHECK trong V28. */
    private static final Pattern SAFE_LINK = Pattern.compile("^(/[^/].*|/|https://\\S+)$");

    /** Bảng của từng loại nội dung; tên bảng chỉ lấy từ đây, không bao giờ từ input. */
    enum Kind {
        BANNER("cms_banners", "Banner"),
        THEME("cms_themes", "Giao diện mùa lễ hội"),
        ARTICLE("cms_articles", "Bài viết");

        final String table;
        final String label;

        Kind(String table, String label) {
            this.table = table;
            this.label = label;
        }
    }

    record Locked(String status, LocalDateTime startsAt, LocalDateTime endsAt) {
    }

    private final NamedParameterJdbcTemplate jdbc;
    private final StorageService storage;

    // ------------------------------------------------------------------ đọc

    /** Các cột tên người thao tác, nối vào SELECT của từng loại (alias bảng chính là {@code c}). */
    static String actorColumns() {
        return """
                , coalesce(cb.full_name, cb.username) as created_by_name,
                  coalesce(ub.full_name, ub.username) as updated_by_name,
                  coalesce(sb.full_name, sb.username) as submitted_by_name,
                  coalesce(db.full_name, db.username) as decided_by_name
                """;
    }

    /** Cột chiến dịch gắn kèm và tổng lượt xem / click (alias bảng chính là {@code c}). */
    static String insightColumns(Kind kind) {
        String type = kind.name();
        return """
                , mc.code as campaign_code, mc.name as campaign_name,
                  coalesce((select sum(s.views) from cms_content_stats s where s.content_type = '%s' and s.content_id = c.id), 0) as total_views,
                  coalesce((select sum(s.clicks) from cms_content_stats s where s.content_type = '%s' and s.content_id = c.id), 0) as total_clicks
                """.formatted(type, type);
    }

    static String insightJoins() {
        return " left join marketing_campaigns mc on mc.id = c.marketing_campaign_id\n";
    }

    static ContentDtos.CampaignRef campaign(ResultSet rs) throws SQLException {
        UUID id = rs.getObject("marketing_campaign_id", UUID.class);
        return id == null ? null : new ContentDtos.CampaignRef(id, rs.getString("campaign_code"), rs.getString("campaign_name"));
    }

    static ContentDtos.Stats stats(ResultSet rs) throws SQLException {
        return new ContentDtos.Stats(rs.getLong("total_views"), rs.getLong("total_clicks"));
    }

    /**
     * Chiến dịch được gắn: phải tồn tại và chưa Hủy / Bị từ chối. Trả null khi bỏ trống.
     */
    UUID linkableCampaign(UUID campaignId) {
        if (campaignId == null) return null;
        List<String> status = jdbc.queryForList("select status from marketing_campaigns where id = :id",
                new MapSqlParameterSource("id", campaignId), String.class);
        if (status.isEmpty()) throw BusinessException.badRequest("Chiến dịch marketing không tồn tại");
        if (Set.of("CANCELLED", "REJECTED").contains(status.get(0)))
            throw BusinessException.badRequest("Không gắn được nội dung vào chiến dịch đã hủy hoặc bị từ chối");
        return campaignId;
    }

    static String actorJoins() {
        return """
                 left join users cb on cb.id = c.created_by
                 left join users ub on ub.id = c.updated_by
                 left join users sb on sb.id = c.submitted_by
                 left join users db on db.id = c.decided_by
                """;
    }

    /** Điều kiện lọc trạng thái / giai đoạn chung; trả về phần " and ..." đã thêm tham số vào {@code p}. */
    static String filters(String status, String phase, MapSqlParameterSource p, LocalDateTime now) {
        StringBuilder where = new StringBuilder();
        if (StringUtils.hasText(status)) {
            p.addValue("status", oneOf(status, STATUSES, "Trạng thái không hợp lệ"));
            where.append(" and c.status = :status");
        }
        if (StringUtils.hasText(phase)) {
            String value = oneOf(phase, PHASES, "Giai đoạn không hợp lệ");
            p.addValue("now", DbTimes.toDb(now));
            where.append(" and c.status = 'APPROVED' and ").append(switch (value) {
                case "UPCOMING" -> "c.starts_at > :now";
                case "RUNNING" -> "c.starts_at <= :now and (c.ends_at is null or c.ends_at > :now)";
                default -> "c.ends_at <= :now";
            });
        }
        return where.toString();
    }

    static Workflow workflow(ResultSet rs, LocalDateTime now) throws SQLException {
        String status = rs.getString("status");
        LocalDateTime starts = DbTimes.fromDb(rs.getObject("starts_at"));
        LocalDateTime ends = DbTimes.fromDb(rs.getObject("ends_at"));
        return new Workflow(status, phase(status, starts, ends, now), rs.getString("created_by_name"),
                DbTimes.fromDb(rs.getObject("created_at")), rs.getString("updated_by_name"),
                DbTimes.fromDb(rs.getObject("updated_at")), rs.getString("submitted_by_name"),
                DbTimes.fromDb(rs.getObject("submitted_at")), rs.getString("decided_by_name"),
                DbTimes.fromDb(rs.getObject("decided_at")), rs.getString("decision_note"));
    }

    static String phase(String status, LocalDateTime starts, LocalDateTime ends, LocalDateTime now) {
        if (!APPROVED.equals(status)) return null;
        if (now.isBefore(starts)) return "UPCOMING";
        return ends == null || now.isBefore(ends) ? "RUNNING" : "ENDED";
    }

    static Actions actions(ContentActor actor, String status, LocalDateTime ends, LocalDateTime now) {
        boolean manage = actor.canManage();
        boolean publish = actor.canPublish();
        boolean editable = EDITABLE.contains(status);
        boolean notOver = ends == null || ends.isAfter(now);
        return new Actions(
                manage && editable,
                manage && editable && notOver,
                manage && PENDING.equals(status),
                publish && (PENDING.equals(status) || DRAFT.equals(status)) && notOver,
                publish && PENDING.equals(status),
                (manage || publish) && APPROVED.equals(status),
                manage && editable);
    }

    // ------------------------------------------------------------------ ghi

    Locked lock(Kind kind, UUID id) {
        try {
            return jdbc.queryForObject("select status, starts_at, ends_at from " + kind.table + " where id = :id for update",
                    new MapSqlParameterSource("id", id), (rs, i) -> new Locked(rs.getString("status"),
                            DbTimes.fromDb(rs.getObject("starts_at")), DbTimes.fromDb(rs.getObject("ends_at"))));
        } catch (EmptyResultDataAccessException e) {
            throw BusinessException.notFound(kind.label + " không tồn tại");
        }
    }

    void requireEditable(Kind kind, Locked c) {
        if (!EDITABLE.contains(c.status()))
            throw BusinessException.conflict("Chỉ sửa được " + kind.label.toLowerCase() + " đang Nháp hoặc Bị từ chối"
                    + (APPROVED.equals(c.status()) ? " — hãy gỡ xuống trước khi sửa" : ""));
    }

    void submit(Kind kind, UUID id, UUID actor) {
        Locked c = lock(kind, id);
        if (!EDITABLE.contains(c.status())) throw BusinessException.conflict("Chỉ gửi duyệt được nội dung đang Nháp hoặc Bị từ chối");
        requireNotOver(c);
        jdbc.update("update " + kind.table + """
                 set status = 'PENDING_APPROVAL', submitted_by = :actor, submitted_at = (now() at time zone 'UTC'),
                     decided_by = null, decided_at = null, decision_note = null
                where id = :id""", params(id, actor));
    }

    void withdraw(Kind kind, UUID id, UUID actor) {
        Locked c = lock(kind, id);
        if (!PENDING.equals(c.status())) throw BusinessException.conflict("Chỉ rút lại được nội dung đang Chờ duyệt");
        jdbc.update("update " + kind.table + """
                 set status = 'DRAFT', updated_by = :actor, updated_at = (now() at time zone 'UTC')
                where id = :id""", params(id, actor));
    }

    /** Duyệt từ Chờ duyệt hoặc duyệt thẳng từ Nháp; trả về khung thời gian để người gọi kiểm tra trùng lịch. */
    Locked approve(Kind kind, UUID id, UUID actor, String note) {
        Locked c = lock(kind, id);
        if (!PENDING.equals(c.status()) && !DRAFT.equals(c.status()))
            throw BusinessException.conflict("Chỉ duyệt được nội dung đang Nháp hoặc Chờ duyệt");
        requireNotOver(c);
        jdbc.update("update " + kind.table + """
                 set status = 'APPROVED', decided_by = :actor, decided_at = (now() at time zone 'UTC'), decision_note = :note,
                     submitted_by = coalesce(submitted_by, :actor), submitted_at = coalesce(submitted_at, now() at time zone 'UTC')
                where id = :id""", params(id, actor).addValue("note", trim(note)));
        return c;
    }

    void reject(Kind kind, UUID id, UUID actor, String reason) {
        Locked c = lock(kind, id);
        if (!PENDING.equals(c.status())) throw BusinessException.conflict("Chỉ từ chối được nội dung đang Chờ duyệt");
        jdbc.update("update " + kind.table + """
                 set status = 'REJECTED', decided_by = :actor, decided_at = (now() at time zone 'UTC'), decision_note = :note
                where id = :id""", params(id, actor).addValue("note", trim(reason)));
    }

    /** Gỡ nội dung đã duyệt khỏi trang khách, đưa về Nháp để sửa và duyệt lại. */
    void unpublish(Kind kind, UUID id, UUID actor, String reason) {
        Locked c = lock(kind, id);
        if (!APPROVED.equals(c.status())) throw BusinessException.conflict("Chỉ gỡ được nội dung đã duyệt");
        jdbc.update("update " + kind.table + """
                 set status = 'DRAFT', decided_by = null, decided_at = null, decision_note = :note,
                     updated_by = :actor, updated_at = (now() at time zone 'UTC')
                where id = :id""", params(id, actor).addValue("note", "Đã gỡ: " + trim(reason)));
    }

    void delete(Kind kind, UUID id, Collection<String> imagePublicIds) {
        Locked c = lock(kind, id);
        if (!EDITABLE.contains(c.status())) throw BusinessException.conflict("Chỉ xóa được nội dung đang Nháp hoặc Bị từ chối");
        jdbc.update("delete from " + kind.table + " where id = :id", new MapSqlParameterSource("id", id));
        jdbc.update("delete from cms_content_stats where content_type = :type and content_id = :id",
                new MapSqlParameterSource("id", id).addValue("type", kind.name()));
        deleteImagesAfterCommit(imagePublicIds);
    }

    // ------------------------------------------------------------------ kiểm tra dữ liệu

    static String oneOf(String value, Set<String> allowed, String message) {
        String normalized = value == null ? "" : value.trim().toUpperCase();
        if (!allowed.contains(normalized)) throw BusinessException.badRequest(message);
        return normalized;
    }

    static String trim(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    static void requireWindow(LocalDateTime starts, LocalDateTime ends) {
        if (ends != null && !ends.isAfter(starts)) throw BusinessException.badRequest("Thời gian kết thúc phải sau thời gian bắt đầu");
    }

    static String safeLink(String value, String field) {
        String link = trim(value);
        if (link != null && !SAFE_LINK.matcher(link).matches())
            throw BusinessException.badRequest(field + " phải là đường dẫn trong trang (bắt đầu bằng /) hoặc https://");
        return link;
    }

    /**
     * Ảnh phải là kết quả upload qua {@code /api/admin/content/images}: URL https chứa public id nằm trong thư mục CMS.
     * Không nhận URL tùy ý để trang khách không tải ảnh từ nguồn lạ.
     */
    static void requireUploadedImage(String url, String publicId, String field) {
        if (url == null && publicId == null) return;
        if (url == null || publicId == null || !url.startsWith("https://") || !publicId.startsWith(ContentImages.FOLDER_PREFIX)
                || !url.contains(publicId))
            throw BusinessException.badRequest(field + " không hợp lệ, hãy tải ảnh lên lại");
    }

    /** Xóa ảnh cũ trên kho lưu trữ sau khi transaction commit, bỏ qua lỗi (ảnh mồ côi không ảnh hưởng nghiệp vụ). */
    void deleteImagesAfterCommit(Collection<String> publicIds) {
        List<String> ids = publicIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) return;
        Runnable cleanup = () -> ids.forEach(id -> {
            try {
                storage.deleteImage(id);
            } catch (RuntimeException e) {
                log.warn("Không xóa được ảnh CMS {}: {}", id, e.getMessage());
            }
        });
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    cleanup.run();
                }
            });
        } else {
            cleanup.run();
        }
    }

    private static void requireNotOver(Locked c) {
        if (c.endsAt() != null && !c.endsAt().isAfter(LocalDateTime.now()))
            throw BusinessException.conflict("Đã qua thời gian kết thúc, hãy sửa lại thời gian trước");
    }

    private static MapSqlParameterSource params(UUID id, UUID actor) {
        return new MapSqlParameterSource("id", id).addValue("actor", actor);
    }
}
