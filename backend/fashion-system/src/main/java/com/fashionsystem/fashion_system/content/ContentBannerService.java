package com.fashionsystem.fashion_system.content;

import static com.fashionsystem.fashion_system.content.ContentWorkflow.oneOf;
import static com.fashionsystem.fashion_system.content.ContentWorkflow.trim;

import com.fashionsystem.fashion_system.audit.BusinessAudit;
import com.fashionsystem.fashion_system.content.ContentDtos.Banner;
import com.fashionsystem.fashion_system.content.ContentDtos.BannerRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicBanner;
import com.fashionsystem.fashion_system.content.ContentWorkflow.Kind;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.util.DbTimes;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Banner trên trang khách hàng. Banner đã duyệt tự hiện trong khung thời gian của nó, theo {@code sort_order} tăng dần.
 * Khi vị trí Banner chính trang chủ không có banner nào đang chạy, trang khách quay về banner tự sinh từ bộ sưu tập.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentBannerService {
    static final Set<String> PLACEMENTS = Set.of("HOME_HERO", "HOME_STRIP", "PROMOTION_PAGE");
    private static final Set<String> TONES = Set.of("LIGHT", "DARK");
    /** Giới hạn số banner trả cho trang khách mỗi vị trí, để một vị trí không bị kéo quá dài. */
    private static final int PUBLIC_LIMIT = 8;

    private static final String SELECT = "select c.*" + ContentWorkflow.actorColumns() + ContentWorkflow.insightColumns(Kind.BANNER)
            + " from cms_banners c" + ContentWorkflow.actorJoins() + ContentWorkflow.insightJoins();

    private final NamedParameterJdbcTemplate jdbc;
    private final ContentWorkflow workflow;

    // ------------------------------------------------------------------ admin: đọc

    public Page<Banner> list(ContentActor actor, String placement, String status, String phase, String keyword, Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        MapSqlParameterSource p = new MapSqlParameterSource();
        StringBuilder where = new StringBuilder(" where true");
        if (StringUtils.hasText(placement)) {
            p.addValue("placement", oneOf(placement, PLACEMENTS, "Vị trí banner không hợp lệ"));
            where.append(" and c.placement = :placement");
        }
        where.append(ContentWorkflow.filters(status, phase, p, now));
        if (StringUtils.hasText(keyword)) {
            p.addValue("keyword", "%" + keyword.trim() + "%");
            where.append(" and (c.title ilike :keyword or c.eyebrow ilike :keyword)");
        }
        Long total = jdbc.queryForObject("select count(*) from cms_banners c" + where, p, Long.class);
        p.addValue("limit", pageable.getPageSize()).addValue("offset", pageable.getOffset());
        List<Banner> rows = jdbc.query(SELECT + where
                        + " order by c.placement, c.sort_order, c.starts_at desc, c.id limit :limit offset :offset",
                p, (rs, i) -> map(rs, actor, now));
        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }

    public Banner detail(ContentActor actor, UUID id) {
        LocalDateTime now = LocalDateTime.now();
        try {
            return jdbc.queryForObject(SELECT + " where c.id = :id", new MapSqlParameterSource("id", id), (rs, i) -> map(rs, actor, now));
        } catch (EmptyResultDataAccessException e) {
            throw BusinessException.notFound("Banner không tồn tại");
        }
    }

    // ------------------------------------------------------------------ admin: ghi

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner create(ContentActor actor, BannerRequest request) {
        UUID id = jdbc.queryForObject("""
                insert into cms_banners(placement, eyebrow, title, description, cta_label, link_url, image_url, image_public_id,
                                        mobile_image_url, mobile_image_public_id, text_tone, sort_order, starts_at, ends_at,
                                        marketing_campaign_id, created_by)
                values (:placement, :eyebrow, :title, :description, :ctaLabel, :linkUrl, :imageUrl, :imagePublicId,
                        :mobileImageUrl, :mobileImagePublicId, :textTone, :sortOrder, :startsAt, :endsAt, :campaign, :actor)
                returning id""", fields(request).addValue("actor", actor.id()), UUID.class);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner update(ContentActor actor, UUID id, BannerRequest request) {
        ContentWorkflow.Locked locked = workflow.lock(Kind.BANNER, id);
        workflow.requireEditable(Kind.BANNER, locked);
        List<String> oldImages = images(id);
        MapSqlParameterSource f = fields(request);
        jdbc.update("""
                update cms_banners set placement = :placement, eyebrow = :eyebrow, title = :title, description = :description,
                       cta_label = :ctaLabel, link_url = :linkUrl, image_url = :imageUrl, image_public_id = :imagePublicId,
                       mobile_image_url = :mobileImageUrl, mobile_image_public_id = :mobileImagePublicId,
                       text_tone = :textTone, sort_order = :sortOrder, starts_at = :startsAt, ends_at = :endsAt,
                       marketing_campaign_id = :campaign, updated_by = :actor, updated_at = (now() at time zone 'UTC')
                where id = :id""", f.addValue("id", id).addValue("actor", actor.id()));
        List<String> kept = List.of(Objects.toString(f.getValue("imagePublicId"), ""),
                Objects.toString(f.getValue("mobileImagePublicId"), ""));
        workflow.deleteImagesAfterCommit(oldImages.stream().filter(old -> !kept.contains(old)).toList());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner submit(ContentActor actor, UUID id) {
        requireImage(id);
        workflow.submit(Kind.BANNER, id, actor.id());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner withdraw(ContentActor actor, UUID id) {
        workflow.withdraw(Kind.BANNER, id, actor.id());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner approve(ContentActor actor, UUID id, String note) {
        requireImage(id);
        workflow.approve(Kind.BANNER, id, actor.id(), note);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner reject(ContentActor actor, UUID id, String reason) {
        workflow.reject(Kind.BANNER, id, actor.id(), reason);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Banner unpublish(ContentActor actor, UUID id, String reason) {
        workflow.unpublish(Kind.BANNER, id, actor.id(), reason);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public void delete(UUID id) {
        workflow.delete(Kind.BANNER, id, images(id));
    }

    // ------------------------------------------------------------------ trang khách

    /** Banner đã duyệt đang trong khung thời gian của một vị trí, theo thứ tự hiển thị. */
    public List<PublicBanner> live(String placement) {
        MapSqlParameterSource p = new MapSqlParameterSource("placement", oneOf(placement, PLACEMENTS, "Vị trí banner không hợp lệ"))
                .addValue("now", DbTimes.toDb(LocalDateTime.now())).addValue("limit", PUBLIC_LIMIT);
        return jdbc.query("""
                select id, placement, eyebrow, title, description, cta_label, link_url, image_url, mobile_image_url, text_tone
                from cms_banners
                where placement = :placement and status = 'APPROVED' and starts_at <= :now and ends_at > :now
                order by sort_order, starts_at desc, id
                limit :limit""", p, (rs, i) -> new PublicBanner(rs.getObject("id", UUID.class), rs.getString("placement"),
                rs.getString("eyebrow"), rs.getString("title"), rs.getString("description"), rs.getString("cta_label"),
                rs.getString("link_url"), rs.getString("image_url"), rs.getString("mobile_image_url"), rs.getString("text_tone")));
    }

    // ------------------------------------------------------------------ nội bộ

    private MapSqlParameterSource fields(BannerRequest r) {
        ContentWorkflow.requireWindow(r.startsAt(), r.endsAt());
        String imageUrl = trim(r.imageUrl());
        String imageId = trim(r.imagePublicId());
        String mobileUrl = trim(r.mobileImageUrl());
        String mobileId = trim(r.mobileImagePublicId());
        ContentWorkflow.requireUploadedImage(imageUrl, imageId, "Ảnh banner");
        ContentWorkflow.requireUploadedImage(mobileUrl, mobileId, "Ảnh banner cho điện thoại");
        String cta = trim(r.ctaLabel());
        String link = ContentWorkflow.safeLink(r.linkUrl(), "Đường dẫn");
        if (cta != null && link == null) throw BusinessException.badRequest("Nút bấm cần có đường dẫn");
        return new MapSqlParameterSource(Map.of(
                "placement", oneOf(r.placement(), PLACEMENTS, "Vị trí banner không hợp lệ"),
                "title", r.title().trim(),
                "textTone", StringUtils.hasText(r.textTone()) ? oneOf(r.textTone(), TONES, "Màu chữ không hợp lệ") : "LIGHT",
                "sortOrder", r.sortOrder() == null ? 0 : r.sortOrder(),
                "startsAt", DbTimes.toDb(r.startsAt()),
                "endsAt", DbTimes.toDb(r.endsAt())))
                .addValue("eyebrow", trim(r.eyebrow()))
                .addValue("description", trim(r.description()))
                .addValue("ctaLabel", cta)
                .addValue("linkUrl", link)
                .addValue("imageUrl", imageUrl)
                .addValue("imagePublicId", imageId)
                .addValue("mobileImageUrl", mobileUrl)
                .addValue("mobileImagePublicId", mobileId)
                .addValue("campaign", workflow.linkableCampaign(r.marketingCampaignId()));
    }

    private void requireImage(UUID id) {
        List<String> urls = jdbc.queryForList("select image_url from cms_banners where id = :id",
                new MapSqlParameterSource("id", id), String.class);
        if (urls.isEmpty()) throw BusinessException.notFound("Banner không tồn tại");
        if (urls.get(0) == null) throw BusinessException.badRequest("Banner cần có ảnh trước khi gửi duyệt hoặc duyệt");
    }

    private List<String> images(UUID id) {
        List<String> ids = new ArrayList<>();
        jdbc.query("select image_public_id, mobile_image_public_id from cms_banners where id = :id",
                new MapSqlParameterSource("id", id), (RowCallbackHandler) rs -> {
                    ids.add(rs.getString("image_public_id"));
                    ids.add(rs.getString("mobile_image_public_id"));
                });
        return ids.stream().filter(Objects::nonNull).toList();
    }

    private static Banner map(ResultSet rs, ContentActor actor, LocalDateTime now) throws SQLException {
        LocalDateTime ends = DbTimes.fromDb(rs.getObject("ends_at"));
        return new Banner(rs.getObject("id", UUID.class), rs.getString("placement"), rs.getString("eyebrow"),
                rs.getString("title"), rs.getString("description"), rs.getString("cta_label"), rs.getString("link_url"),
                rs.getString("image_url"), rs.getString("image_public_id"), rs.getString("mobile_image_url"),
                rs.getString("mobile_image_public_id"), rs.getString("text_tone"), rs.getInt("sort_order"),
                DbTimes.fromDb(rs.getObject("starts_at")), ends, ContentWorkflow.workflow(rs, now),
                ContentWorkflow.actions(actor, rs.getString("status"), ends, now), ContentWorkflow.campaign(rs),
                ContentWorkflow.stats(rs));
    }
}
