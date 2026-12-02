package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.content.ContentDtos.CampaignOption;
import com.fashionsystem.fashion_system.content.ContentDtos.CampaignRef;
import com.fashionsystem.fashion_system.content.ContentDtos.Performance;
import com.fashionsystem.fashion_system.content.ContentDtos.PerformanceRow;
import com.fashionsystem.fashion_system.content.ContentDtos.TrackEvent;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.util.DbTimes;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Hiệu quả nội dung trang khách: ghi nhận lượt xem / click từ trình duyệt (gộp theo ngày giờ Việt Nam) và báo cáo.
 * Chỉ nội dung đang hiển thị mới được tính, để không ai đẩy số cho bài nháp / banner đã gỡ.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentStatsService {
    private static final ZoneId ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final Set<String> TYPES = Set.of("BANNER", "THEME", "ARTICLE");
    private static final Set<String> ACTIONS = Set.of("VIEW", "CLICK");
    private static final long MAX_RANGE_DAYS = 366;
    private static final String LIVE = "status = 'APPROVED' and starts_at <= :now and (ends_at is null or ends_at > :now)";

    /** Một nguồn nội dung trong báo cáo: bảng, loại, tiêu đề và mô tả phụ. */
    private record Source(String type, String table, String title, String detail) {
    }

    private static final List<Source> SOURCES = List.of(
            new Source("BANNER", "cms_banners", "c.title", "c.placement"),
            new Source("THEME", "cms_themes", "c.name", "c.preset"),
            new Source("ARTICLE", "cms_articles", "c.title", "c.category"));

    private final NamedParameterJdbcTemplate jdbc;

    // ------------------------------------------------------------------ ghi nhận

    /** Ghi nhận một lô sự kiện; sự kiện không hợp lệ hoặc của nội dung không hiển thị bị bỏ qua (không báo lỗi). */
    @Transactional
    public void record(List<TrackEvent> events) {
        if (events == null || events.isEmpty()) return;
        Map<String, long[]> counts = new LinkedHashMap<>();
        for (TrackEvent e : events) {
            String type = e.type() == null ? "" : e.type().trim().toUpperCase();
            String action = e.action() == null ? "" : e.action().trim().toUpperCase();
            if (!TYPES.contains(type) || !ACTIONS.contains(action) || e.id() == null) continue;
            long[] c = counts.computeIfAbsent(type + ":" + e.id(), k -> new long[2]);
            c[action.equals("VIEW") ? 0 : 1]++;
        }
        LocalDate today = LocalDate.now(ZONE);
        LocalDateTime now = DbTimes.toDb(LocalDateTime.now());
        counts.forEach((key, c) -> {
            String type = key.substring(0, key.indexOf(':'));
            UUID id = UUID.fromString(key.substring(key.indexOf(':') + 1));
            MapSqlParameterSource p = new MapSqlParameterSource("type", type).addValue("id", id).addValue("day", today)
                    .addValue("views", c[0]).addValue("clicks", c[1]).addValue("now", now);
            jdbc.update("insert into cms_content_stats(content_type, content_id, day, views, clicks) "
                    + "select :type, :id, :day, :views, :clicks where exists (select 1 from " + table(type)
                    + " where id = :id and " + LIVE + ") "
                    + "on conflict (content_type, content_id, day) do update set "
                    + "views = cms_content_stats.views + excluded.views, clicks = cms_content_stats.clicks + excluded.clicks", p);
        });
    }

    // ------------------------------------------------------------------ báo cáo

    /** Hiệu quả trong khoảng ngày (mặc định 30 ngày gần nhất), sắp theo click rồi lượt xem. */
    public Performance performance(LocalDate from, LocalDate to, String type, UUID campaignId) {
        LocalDate end = to == null ? LocalDate.now(ZONE) : to;
        LocalDate start = from == null ? end.minusDays(29) : from;
        if (end.isBefore(start)) throw BusinessException.badRequest("Ngày kết thúc phải sau ngày bắt đầu");
        if (ChronoUnit.DAYS.between(start, end) > MAX_RANGE_DAYS) throw BusinessException.badRequest("Khoảng thời gian tối đa 1 năm");
        String only = StringUtils.hasText(type) ? ContentWorkflow.oneOf(type, TYPES, "Loại nội dung không hợp lệ") : null;
        List<PerformanceRow> rows = rows(only, campaignId, start, end, false);
        long views = rows.stream().mapToLong(PerformanceRow::views).sum();
        long clicks = rows.stream().mapToLong(PerformanceRow::clicks).sum();
        return new Performance(start, end, views, clicks, rows);
    }

    /** Mọi nội dung gắn với một chiến dịch, kèm tổng lượt xem / click từ trước tới nay. */
    public List<PerformanceRow> forCampaign(UUID campaignId) {
        return rows(null, campaignId, null, null, true);
    }

    /** Chiến dịch có thể gắn nội dung: chưa hủy / bị từ chối và chưa kết thúc quá 30 ngày. */
    public List<CampaignOption> campaignOptions() {
        MapSqlParameterSource p = new MapSqlParameterSource("since", DbTimes.toDb(LocalDateTime.now().minusDays(30)));
        return jdbc.query("""
                select id, code, name, status, starts_at, ends_at from marketing_campaigns
                where status in ('DRAFT', 'PENDING_APPROVAL', 'APPROVED') and ends_at > :since
                order by starts_at desc limit 200""", p, (rs, i) -> new CampaignOption(rs.getObject("id", UUID.class),
                rs.getString("code"), rs.getString("name"), rs.getString("status"),
                DbTimes.fromDb(rs.getObject("starts_at")), DbTimes.fromDb(rs.getObject("ends_at"))));
    }

    /**
     * Dòng báo cáo của cả 3 loại nội dung. {@code includeIdle}: giữ cả nội dung chưa có lượt xem (danh sách theo chiến
     * dịch); báo cáo theo khoảng ngày chỉ giữ nội dung có số liệu trong khoảng đó.
     */
    private List<PerformanceRow> rows(String only, UUID campaignId, LocalDate from, LocalDate to, boolean includeIdle) {
        LocalDateTime now = LocalDateTime.now();
        MapSqlParameterSource p = new MapSqlParameterSource("campaign", campaignId).addValue("from", from).addValue("to", to);
        String window = from == null ? "" : " and s.day between :from and :to";
        List<PerformanceRow> rows = new java.util.ArrayList<>();
        for (Source src : SOURCES) {
            if (only != null && !only.equals(src.type())) continue;
            String sql = "select c.id, " + src.title() + " as title, " + src.detail() + " as detail, c.status, c.starts_at, c.ends_at, "
                    + "c.marketing_campaign_id, mc.code as campaign_code, mc.name as campaign_name, "
                    + "coalesce(sum(s.views), 0) as views, coalesce(sum(s.clicks), 0) as clicks "
                    + "from " + src.table() + " c left join marketing_campaigns mc on mc.id = c.marketing_campaign_id "
                    + "left join cms_content_stats s on s.content_type = '" + src.type() + "' and s.content_id = c.id" + window
                    + (campaignId == null ? " where true" : " where c.marketing_campaign_id = :campaign")
                    + " group by c.id, mc.code, mc.name"
                    + (includeIdle ? "" : " having coalesce(sum(s.views), 0) + coalesce(sum(s.clicks), 0) > 0");
            rows.addAll(jdbc.query(sql, p, (rs, i) -> row(src.type(), rs, now)));
        }
        rows.sort(Comparator.comparingLong(PerformanceRow::clicks).thenComparingLong(PerformanceRow::views).reversed());
        return rows;
    }

    private static PerformanceRow row(String type, ResultSet rs, LocalDateTime now) throws SQLException {
        String status = rs.getString("status");
        LocalDateTime starts = DbTimes.fromDb(rs.getObject("starts_at"));
        LocalDateTime ends = DbTimes.fromDb(rs.getObject("ends_at"));
        UUID campaign = rs.getObject("marketing_campaign_id", UUID.class);
        return new PerformanceRow(type, rs.getObject("id", UUID.class), rs.getString("title"), rs.getString("detail"), status,
                ContentWorkflow.phase(status, starts, ends, now), starts, ends,
                campaign == null ? null : new CampaignRef(campaign, rs.getString("campaign_code"), rs.getString("campaign_name")),
                rs.getLong("views"), rs.getLong("clicks"));
    }

    private static String table(String type) {
        return switch (type) {
            case "BANNER" -> "cms_banners";
            case "THEME" -> "cms_themes";
            default -> "cms_articles";
        };
    }
}
