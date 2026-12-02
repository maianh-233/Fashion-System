package com.fashionsystem.fashion_system.content;

import static com.fashionsystem.fashion_system.content.ContentWorkflow.oneOf;
import static com.fashionsystem.fashion_system.content.ContentWorkflow.trim;

import com.fashionsystem.fashion_system.audit.BusinessAudit;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicTheme;
import com.fashionsystem.fashion_system.content.ContentDtos.Theme;
import com.fashionsystem.fashion_system.content.ContentDtos.ThemeRequest;
import com.fashionsystem.fashion_system.content.ContentWorkflow.Kind;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.util.DbTimes;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Giao diện theo mùa lễ hội: một preset (bảng màu và hiệu ứng mặc định, định nghĩa ở frontend) cộng phần tùy chỉnh
 * màu nhấn, hiệu ứng, dải thông báo và ảnh trang trí. Mỗi thời điểm tối đa một giao diện đã duyệt — kiểm tra khi duyệt.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentThemeService {
    static final Set<String> PRESETS = Set.of("TET", "VALENTINE", "MID_AUTUMN", "CHRISTMAS", "BLACK_FRIDAY");
    static final Set<String> EFFECTS = Set.of("NONE", "PETALS", "SNOW", "HEARTS", "LANTERNS", "CONFETTI");
    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private static final String SELECT = "select c.*" + ContentWorkflow.actorColumns() + ContentWorkflow.insightColumns(Kind.THEME)
            + " from cms_themes c" + ContentWorkflow.actorJoins() + ContentWorkflow.insightJoins();

    private final NamedParameterJdbcTemplate jdbc;
    private final ContentWorkflow workflow;

    // ------------------------------------------------------------------ admin: đọc

    public Page<Theme> list(ContentActor actor, String status, String phase, String keyword, Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        MapSqlParameterSource p = new MapSqlParameterSource();
        StringBuilder where = new StringBuilder(" where true").append(ContentWorkflow.filters(status, phase, p, now));
        if (StringUtils.hasText(keyword)) {
            p.addValue("keyword", "%" + keyword.trim() + "%");
            where.append(" and c.name ilike :keyword");
        }
        Long total = jdbc.queryForObject("select count(*) from cms_themes c" + where, p, Long.class);
        p.addValue("limit", pageable.getPageSize()).addValue("offset", pageable.getOffset());
        List<Theme> rows = jdbc.query(SELECT + where + " order by c.starts_at desc, c.id limit :limit offset :offset",
                p, (rs, i) -> map(rs, actor, now));
        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }

    public Theme detail(ContentActor actor, UUID id) {
        LocalDateTime now = LocalDateTime.now();
        try {
            return jdbc.queryForObject(SELECT + " where c.id = :id", new MapSqlParameterSource("id", id), (rs, i) -> map(rs, actor, now));
        } catch (EmptyResultDataAccessException e) {
            throw BusinessException.notFound("Giao diện mùa lễ hội không tồn tại");
        }
    }

    // ------------------------------------------------------------------ admin: ghi

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme create(ContentActor actor, ThemeRequest request) {
        UUID id = jdbc.queryForObject("""
                insert into cms_themes(name, preset, accent_color, effect, announcement_text, announcement_link,
                                       decor_image_url, decor_image_public_id, starts_at, ends_at, marketing_campaign_id, created_by)
                values (:name, :preset, :accentColor, :effect, :announcementText, :announcementLink,
                        :decorImageUrl, :decorImagePublicId, :startsAt, :endsAt, :campaign, :actor)
                returning id""", fields(request).addValue("actor", actor.id()), UUID.class);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme update(ContentActor actor, UUID id, ThemeRequest request) {
        ContentWorkflow.Locked locked = workflow.lock(Kind.THEME, id);
        workflow.requireEditable(Kind.THEME, locked);
        String oldImage = image(id);
        MapSqlParameterSource f = fields(request);
        jdbc.update("""
                update cms_themes set name = :name, preset = :preset, accent_color = :accentColor, effect = :effect,
                       announcement_text = :announcementText, announcement_link = :announcementLink,
                       decor_image_url = :decorImageUrl, decor_image_public_id = :decorImagePublicId,
                       starts_at = :startsAt, ends_at = :endsAt, marketing_campaign_id = :campaign,
                       updated_by = :actor, updated_at = (now() at time zone 'UTC')
                where id = :id""", f.addValue("id", id).addValue("actor", actor.id()));
        if (oldImage != null && !oldImage.equals(f.getValue("decorImagePublicId")))
            workflow.deleteImagesAfterCommit(List.of(oldImage));
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme submit(ContentActor actor, UUID id) {
        workflow.submit(Kind.THEME, id, actor.id());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme withdraw(ContentActor actor, UUID id) {
        workflow.withdraw(Kind.THEME, id, actor.id());
        return detail(actor, id);
    }

    /** Duyệt; khóa advisory để hai lần duyệt đồng thời không cùng lọt qua kiểm tra trùng lịch. */
    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme approve(ContentActor actor, UUID id, String note) {
        jdbc.queryForList("select pg_advisory_xact_lock(hashtext('cms_themes_window'))", new MapSqlParameterSource(), Object.class);
        ContentWorkflow.Locked window = workflow.approve(Kind.THEME, id, actor.id(), note);
        List<String> clashes = jdbc.queryForList("""
                select name from cms_themes
                where status = 'APPROVED' and id <> :id and starts_at < :endsAt and ends_at > :startsAt
                order by starts_at limit 1""", new MapSqlParameterSource("id", id)
                .addValue("startsAt", DbTimes.toDb(window.startsAt())).addValue("endsAt", DbTimes.toDb(window.endsAt())), String.class);
        if (!clashes.isEmpty())
            throw BusinessException.conflict("Trùng thời gian với giao diện “" + clashes.get(0)
                    + "” đã duyệt. Mỗi thời điểm chỉ chạy một giao diện — hãy gỡ giao diện kia hoặc đổi thời gian.");
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme reject(ContentActor actor, UUID id, String reason) {
        workflow.reject(Kind.THEME, id, actor.id(), reason);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Theme unpublish(ContentActor actor, UUID id, String reason) {
        workflow.unpublish(Kind.THEME, id, actor.id(), reason);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public void delete(UUID id) {
        String image = image(id);
        workflow.delete(Kind.THEME, id, image == null ? List.of() : List.of(image));
    }

    // ------------------------------------------------------------------ trang khách

    /** Giao diện đã duyệt đang chạy (tối đa một do kiểm tra khi duyệt; lấy cái bắt đầu muộn nhất cho chắc). */
    public Optional<PublicTheme> live() {
        return jdbc.query("""
                select id, name, preset, accent_color, effect, announcement_text, announcement_link, decor_image_url, ends_at
                from cms_themes
                where status = 'APPROVED' and starts_at <= :now and ends_at > :now
                order by starts_at desc, id limit 1""", new MapSqlParameterSource("now", DbTimes.toDb(LocalDateTime.now())),
                (rs, i) -> new PublicTheme(rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("preset"),
                        rs.getString("accent_color"), rs.getString("effect"), rs.getString("announcement_text"),
                        rs.getString("announcement_link"), rs.getString("decor_image_url"),
                        DbTimes.fromDb(rs.getObject("ends_at")))).stream().findFirst();
    }

    // ------------------------------------------------------------------ nội bộ

    private MapSqlParameterSource fields(ThemeRequest r) {
        ContentWorkflow.requireWindow(r.startsAt(), r.endsAt());
        String color = trim(r.accentColor());
        if (color != null && !COLOR.matcher(color).matches()) throw BusinessException.badRequest("Màu nhấn phải có dạng #RRGGBB");
        String imageUrl = trim(r.decorImageUrl());
        String imageId = trim(r.decorImagePublicId());
        ContentWorkflow.requireUploadedImage(imageUrl, imageId, "Ảnh trang trí");
        String text = trim(r.announcementText());
        String link = ContentWorkflow.safeLink(r.announcementLink(), "Đường dẫn thông báo");
        if (link != null && text == null) throw BusinessException.badRequest("Đường dẫn cần đi kèm nội dung dải thông báo");
        return new MapSqlParameterSource("name", r.name().trim())
                .addValue("preset", oneOf(r.preset(), PRESETS, "Mẫu giao diện không hợp lệ"))
                .addValue("accentColor", color == null ? null : color.toLowerCase())
                .addValue("effect", StringUtils.hasText(r.effect()) ? oneOf(r.effect(), EFFECTS, "Hiệu ứng không hợp lệ") : "NONE")
                .addValue("announcementText", text)
                .addValue("announcementLink", link)
                .addValue("decorImageUrl", imageUrl)
                .addValue("decorImagePublicId", imageId)
                .addValue("startsAt", DbTimes.toDb(r.startsAt()))
                .addValue("endsAt", DbTimes.toDb(r.endsAt()))
                .addValue("campaign", workflow.linkableCampaign(r.marketingCampaignId()));
    }

    private String image(UUID id) {
        return jdbc.queryForList("select decor_image_public_id from cms_themes where id = :id",
                new MapSqlParameterSource("id", id), String.class).stream().filter(Objects::nonNull).findFirst().orElse(null);
    }

    private static Theme map(ResultSet rs, ContentActor actor, LocalDateTime now) throws SQLException {
        LocalDateTime ends = DbTimes.fromDb(rs.getObject("ends_at"));
        return new Theme(rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("preset"),
                rs.getString("accent_color"), rs.getString("effect"), rs.getString("announcement_text"),
                rs.getString("announcement_link"), rs.getString("decor_image_url"), rs.getString("decor_image_public_id"),
                DbTimes.fromDb(rs.getObject("starts_at")), ends, ContentWorkflow.workflow(rs, now),
                ContentWorkflow.actions(actor, rs.getString("status"), ends, now), ContentWorkflow.campaign(rs),
                ContentWorkflow.stats(rs));
    }
}
