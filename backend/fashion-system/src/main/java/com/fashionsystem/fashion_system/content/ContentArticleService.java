package com.fashionsystem.fashion_system.content;

import static com.fashionsystem.fashion_system.content.ContentWorkflow.oneOf;
import static com.fashionsystem.fashion_system.content.ContentWorkflow.trim;

import com.fashionsystem.fashion_system.audit.BusinessAudit;
import com.fashionsystem.fashion_system.content.ContentDtos.Article;
import com.fashionsystem.fashion_system.content.ContentDtos.ArticleRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.ProductRef;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicArticle;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicArticleSummary;
import com.fashionsystem.fashion_system.content.ContentWorkflow.Kind;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.util.DbTimes;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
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
 * Bài viết trên trang khách: "Tin tức thời trang" và "Mẹo phối đồ". Soạn bằng TipTap, HTML được lọc ({@link ArticleHtml})
 * trước khi lưu. Bài đã duyệt tự hiện từ {@code starts_at} (hẹn giờ đăng) tới {@code ends_at} nếu có.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContentArticleService {
    static final Set<String> CATEGORIES = Set.of("NEWS", "STYLING_TIPS");
    private static final Pattern SLUG = Pattern.compile("^[a-z0-9]+(-[a-z0-9]+)*$");
    /** Ảnh trong thân bài do CMS tải lên: lấy public id từ URL để dọn khi ảnh bị gỡ khỏi bài. */
    private static final Pattern BODY_IMAGE = Pattern.compile("(" + Pattern.quote(ContentImages.FOLDER_PREFIX) + "articles/[0-9a-fA-F-]{36})");
    private static final int RELATED_LIMIT = 3;

    private static final String SELECT = "select c.*" + ContentWorkflow.actorColumns() + ContentWorkflow.insightColumns(Kind.ARTICLE)
            + " from cms_articles c" + ContentWorkflow.actorJoins() + ContentWorkflow.insightJoins();
    private static final String LIVE = " status = 'APPROVED' and starts_at <= :now and (ends_at is null or ends_at > :now)";
    private static final String SUMMARY_COLUMNS = "id, category, title, slug, excerpt, author_name, cover_image_url, "
            + "reading_minutes, featured, starts_at, body_html";

    private final NamedParameterJdbcTemplate jdbc;
    private final ContentWorkflow workflow;

    // ------------------------------------------------------------------ admin: đọc

    public Page<Article> list(ContentActor actor, String category, String status, String phase, String keyword, Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        MapSqlParameterSource p = new MapSqlParameterSource();
        StringBuilder where = new StringBuilder(" where true");
        if (StringUtils.hasText(category)) {
            p.addValue("category", oneOf(category, CATEGORIES, "Chuyên mục không hợp lệ"));
            where.append(" and c.category = :category");
        }
        where.append(ContentWorkflow.filters(status, phase, p, now));
        if (StringUtils.hasText(keyword)) {
            p.addValue("keyword", "%" + keyword.trim() + "%");
            where.append(" and (c.title ilike :keyword or c.slug ilike :keyword)");
        }
        Long total = jdbc.queryForObject("select count(*) from cms_articles c" + where, p, Long.class);
        p.addValue("limit", pageable.getPageSize()).addValue("offset", pageable.getOffset());
        List<Article> rows = jdbc.query(SELECT + where + " order by c.starts_at desc, c.id limit :limit offset :offset",
                p, (rs, i) -> map(rs, actor, now, List.of(), false));
        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }

    public Article detail(ContentActor actor, UUID id) {
        LocalDateTime now = LocalDateTime.now();
        List<ProductRef> products = products(id);
        try {
            return jdbc.queryForObject(SELECT + " where c.id = :id", new MapSqlParameterSource("id", id),
                    (rs, i) -> map(rs, actor, now, products, true));
        } catch (EmptyResultDataAccessException e) {
            throw BusinessException.notFound("Bài viết không tồn tại");
        }
    }

    // ------------------------------------------------------------------ admin: ghi

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article create(ContentActor actor, ArticleRequest request) {
        Fields f = fields(request, null);
        UUID id = jdbc.queryForObject("""
                insert into cms_articles(category, title, slug, excerpt, author_name, cover_image_url, cover_image_public_id,
                                         body_html, reading_minutes, seo_title, seo_description, featured, starts_at, ends_at,
                                         marketing_campaign_id, created_by)
                values (:category, :title, :slug, :excerpt, :authorName, :coverUrl, :coverId, :bodyHtml, :readingMinutes,
                        :seoTitle, :seoDescription, :featured, :startsAt, :endsAt, :campaign, :actor)
                returning id""", f.params().addValue("actor", actor.id()), UUID.class);
        saveProducts(id, f.productIds());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article update(ContentActor actor, UUID id, ArticleRequest request) {
        ContentWorkflow.Locked locked = workflow.lock(Kind.ARTICLE, id);
        workflow.requireEditable(Kind.ARTICLE, locked);
        Set<String> oldImages = images(id);
        Fields f = fields(request, id);
        jdbc.update("""
                update cms_articles set category = :category, title = :title, slug = :slug, excerpt = :excerpt,
                       author_name = :authorName, cover_image_url = :coverUrl, cover_image_public_id = :coverId,
                       body_html = :bodyHtml, reading_minutes = :readingMinutes, seo_title = :seoTitle,
                       seo_description = :seoDescription, featured = :featured, starts_at = :startsAt, ends_at = :endsAt,
                       marketing_campaign_id = :campaign, updated_by = :actor, updated_at = (now() at time zone 'UTC')
                where id = :id""", f.params().addValue("id", id).addValue("actor", actor.id()));
        saveProducts(id, f.productIds());
        Set<String> kept = images(id);
        workflow.deleteImagesAfterCommit(unusedElsewhere(id, oldImages.stream().filter(old -> !kept.contains(old)).toList()));
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article submit(ContentActor actor, UUID id) {
        requireReady(id);
        workflow.submit(Kind.ARTICLE, id, actor.id());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article withdraw(ContentActor actor, UUID id) {
        workflow.withdraw(Kind.ARTICLE, id, actor.id());
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article approve(ContentActor actor, UUID id, String note) {
        requireReady(id);
        workflow.approve(Kind.ARTICLE, id, actor.id(), note);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article reject(ContentActor actor, UUID id, String reason) {
        workflow.reject(Kind.ARTICLE, id, actor.id(), reason);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public Article unpublish(ContentActor actor, UUID id, String reason) {
        workflow.unpublish(Kind.ARTICLE, id, actor.id(), reason);
        return detail(actor, id);
    }

    @Transactional
    @BusinessAudit("STOREFRONT_CONTENT")
    public void delete(UUID id) {
        workflow.delete(Kind.ARTICLE, id, unusedElsewhere(id, images(id)));
    }

    // ------------------------------------------------------------------ trang khách

    /** Bài đang hiển thị, bài nổi bật trước rồi mới nhất trước. */
    public Page<PublicArticleSummary> published(String category, Pageable pageable) {
        MapSqlParameterSource p = new MapSqlParameterSource("now", DbTimes.toDb(LocalDateTime.now()));
        StringBuilder where = new StringBuilder(" where" + LIVE);
        if (StringUtils.hasText(category)) {
            p.addValue("category", oneOf(category, CATEGORIES, "Chuyên mục không hợp lệ"));
            where.append(" and category = :category");
        }
        Long total = jdbc.queryForObject("select count(*) from cms_articles" + where, p, Long.class);
        p.addValue("limit", pageable.getPageSize()).addValue("offset", pageable.getOffset());
        List<PublicArticleSummary> rows = jdbc.query("select " + SUMMARY_COLUMNS + " from cms_articles" + where
                + " order by featured desc, starts_at desc, id limit :limit offset :offset", p, (rs, i) -> summary(rs));
        return new PageImpl<>(rows, pageable, total == null ? 0 : total);
    }

    /** Bài đang hiển thị theo slug; bài chưa tới giờ đăng, đã hết hạn hoặc chưa duyệt coi như không tồn tại. */
    public PublicArticle publishedBySlug(String slug) {
        MapSqlParameterSource p = new MapSqlParameterSource("now", DbTimes.toDb(LocalDateTime.now()))
                .addValue("slug", slug == null ? "" : slug.trim().toLowerCase());
        List<PublicArticle> found = jdbc.query("select * from cms_articles where slug = :slug and" + LIVE, p, (rs, i) -> {
            UUID id = rs.getObject("id", UUID.class);
            String category = rs.getString("category");
            return new PublicArticle(id, category, rs.getString("title"), rs.getString("slug"),
                    excerptOf(rs.getString("excerpt"), rs.getString("body_html")), rs.getString("author_name"),
                    rs.getString("cover_image_url"), rs.getString("body_html"), rs.getInt("reading_minutes"),
                    rs.getString("seo_title"), rs.getString("seo_description"), DbTimes.fromDb(rs.getObject("starts_at")),
                    List.of(), List.of());
        });
        if (found.isEmpty()) throw BusinessException.notFound("Bài viết không tồn tại hoặc đã ẩn");
        PublicArticle a = found.get(0);
        List<UUID> productIds = jdbc.queryForList("""
                select ap.product_id from cms_article_products ap where ap.article_id = :id order by ap.sort_order""",
                new MapSqlParameterSource("id", a.id()), UUID.class);
        p.addValue("id", a.id()).addValue("category", a.category()).addValue("limit", RELATED_LIMIT);
        List<PublicArticleSummary> related = jdbc.query("select " + SUMMARY_COLUMNS + " from cms_articles where" + LIVE
                + " and category = :category and id <> :id order by starts_at desc limit :limit", p, (rs, i) -> summary(rs));
        return new PublicArticle(a.id(), a.category(), a.title(), a.slug(), a.excerpt(), a.authorName(), a.coverImageUrl(),
                a.bodyHtml(), a.readingMinutes(), a.seoTitle(), a.seoDescription(), a.publishedAt(), productIds, related);
    }

    // ------------------------------------------------------------------ nội bộ

    private record Fields(MapSqlParameterSource params, List<UUID> productIds) {
    }

    private Fields fields(ArticleRequest r, UUID selfId) {
        ContentWorkflow.requireWindow(r.startsAt(), r.endsAt());
        String title = r.title().trim();
        String coverUrl = trim(r.coverImageUrl());
        String coverId = trim(r.coverImagePublicId());
        ContentWorkflow.requireUploadedImage(coverUrl, coverId, "Ảnh bìa");
        ArticleHtml.Clean body;
        try {
            body = ArticleHtml.clean(r.bodyHtml());
        } catch (IllegalArgumentException e) {
            throw BusinessException.badRequest(e.getMessage());
        }
        List<UUID> productIds = new ArrayList<>(new LinkedHashSet<>(r.productIds() == null ? List.of() : r.productIds()));
        Set<UUID> mentioned = new HashSet<>(productIds);
        mentioned.addAll(body.embeddedProducts());
        if (!mentioned.isEmpty()) {
            Long known = jdbc.queryForObject("select count(*) from products where id in (:ids)",
                    new MapSqlParameterSource("ids", mentioned), Long.class);
            if (known == null || known != mentioned.size()) throw BusinessException.badRequest("Có sản phẩm không tồn tại trong bài viết");
        }
        MapSqlParameterSource p = new MapSqlParameterSource("category", oneOf(r.category(), CATEGORIES, "Chuyên mục không hợp lệ"))
                .addValue("title", title)
                .addValue("slug", slugFor(r.slug(), title, selfId))
                .addValue("excerpt", trim(r.excerpt()))
                .addValue("authorName", trim(r.authorName()))
                .addValue("coverUrl", coverUrl)
                .addValue("coverId", coverId)
                .addValue("bodyHtml", body.html())
                .addValue("readingMinutes", body.readingMinutes())
                .addValue("seoTitle", trim(r.seoTitle()))
                .addValue("seoDescription", trim(r.seoDescription()))
                .addValue("featured", Boolean.TRUE.equals(r.featured()))
                .addValue("startsAt", DbTimes.toDb(r.startsAt()))
                .addValue("endsAt", DbTimes.toDb(r.endsAt()))
                .addValue("campaign", workflow.linkableCampaign(r.marketingCampaignId()));
        return new Fields(p, productIds);
    }

    /**
     * Slug người nhập phải đúng định dạng và chưa bị bài khác dùng. Bỏ trống thì sinh từ tiêu đề và tự thêm hậu tố
     * -2, -3… khi trùng.
     */
    private String slugFor(String requested, String title, UUID selfId) {
        String typed = trim(requested);
        MapSqlParameterSource p = new MapSqlParameterSource("self", selfId == null ? new UUID(0, 0) : selfId);
        if (typed != null) {
            String slug = typed.toLowerCase();
            if (!SLUG.matcher(slug).matches())
                throw BusinessException.badRequest("Đường dẫn bài viết chỉ gồm chữ thường không dấu, số và dấu gạch ngang");
            Long used = jdbc.queryForObject("select count(*) from cms_articles where slug = :slug and id <> :self",
                    p.addValue("slug", slug), Long.class);
            if (used != null && used > 0) throw BusinessException.conflict("Đường dẫn “" + slug + "” đã được bài khác sử dụng");
            return slug;
        }
        String base = ArticleHtml.slugify(title);
        if (base.isEmpty()) base = "bai-viet";
        if (base.length() > 150) base = base.substring(0, 150).replaceAll("-+$", "");
        List<String> taken = jdbc.queryForList("select slug from cms_articles where (slug = :base or slug like :prefix) and id <> :self",
                p.addValue("base", base).addValue("prefix", base + "-%"), String.class);
        if (!taken.contains(base)) return base;
        for (int n = 2; ; n++) {
            String candidate = base + "-" + n;
            if (!taken.contains(candidate)) return candidate;
        }
    }

    private void saveProducts(UUID articleId, List<UUID> productIds) {
        jdbc.update("delete from cms_article_products where article_id = :id", new MapSqlParameterSource("id", articleId));
        for (int i = 0; i < productIds.size(); i++) {
            jdbc.update("insert into cms_article_products(article_id, product_id, sort_order) values (:id, :product, :sort)",
                    new MapSqlParameterSource("id", articleId).addValue("product", productIds.get(i)).addValue("sort", i));
        }
    }

    /** Bài phải có ảnh bìa và nội dung trước khi gửi duyệt / duyệt. */
    private void requireReady(UUID id) {
        List<String[]> rows = jdbc.query("select cover_image_url, body_html from cms_articles where id = :id",
                new MapSqlParameterSource("id", id), (rs, i) -> new String[] {rs.getString(1), rs.getString(2)});
        if (rows.isEmpty()) throw BusinessException.notFound("Bài viết không tồn tại");
        if (rows.get(0)[0] == null) throw BusinessException.badRequest("Bài viết cần có ảnh bìa trước khi gửi duyệt hoặc duyệt");
        if (ArticleHtml.plainText(rows.get(0)[1]).length() < 50)
            throw BusinessException.badRequest("Nội dung bài viết quá ngắn (tối thiểu 50 ký tự)");
    }

    /** Public id của ảnh bìa và ảnh CMS trong thân bài. */
    private Set<String> images(UUID id) {
        Set<String> ids = new HashSet<>();
        jdbc.query("select cover_image_public_id, body_html from cms_articles where id = :id", new MapSqlParameterSource("id", id),
                (org.springframework.jdbc.core.RowCallbackHandler) rs -> {
                    if (rs.getString(1) != null) ids.add(rs.getString(1));
                    Matcher m = BODY_IMAGE.matcher(rs.getString(2) == null ? "" : rs.getString(2));
                    while (m.find()) ids.add(m.group(1));
                });
        return ids;
    }

    /** Chỉ dọn ảnh không còn bài nào khác dùng (ảnh có thể được chép sang bài khác). */
    private List<String> unusedElsewhere(UUID articleId, java.util.Collection<String> publicIds) {
        return publicIds.stream().filter(pid -> {
            Long used = jdbc.queryForObject("""
                    select count(*) from cms_articles
                    where id <> :id and (cover_image_public_id = :pid or position(:pid in body_html) > 0)""",
                    new MapSqlParameterSource("id", articleId).addValue("pid", pid), Long.class);
            return used == null || used == 0;
        }).toList();
    }

    private List<ProductRef> products(UUID articleId) {
        return jdbc.query("""
                select p.id, p.name, p.image_url, p.status from cms_article_products ap join products p on p.id = ap.product_id
                where ap.article_id = :id order by ap.sort_order""", new MapSqlParameterSource("id", articleId),
                (rs, i) -> new ProductRef(rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("image_url"),
                        "ACTIVE".equalsIgnoreCase(rs.getString("status"))));
    }

    /** Tóm tắt: dùng excerpt đã nhập, không có thì cắt từ nội dung. */
    static String excerptOf(String excerpt, String bodyHtml) {
        if (StringUtils.hasText(excerpt)) return excerpt;
        String text = ArticleHtml.plainText(bodyHtml);
        if (text.length() <= 180) return text;
        int cut = text.lastIndexOf(' ', 180);
        return text.substring(0, cut > 120 ? cut : 180) + "…";
    }

    private static PublicArticleSummary summary(ResultSet rs) throws SQLException {
        return new PublicArticleSummary(rs.getObject("id", UUID.class), rs.getString("category"), rs.getString("title"),
                rs.getString("slug"), excerptOf(rs.getString("excerpt"), rs.getString("body_html")), rs.getString("author_name"),
                rs.getString("cover_image_url"), rs.getInt("reading_minutes"), rs.getBoolean("featured"),
                DbTimes.fromDb(rs.getObject("starts_at")));
    }

    private static Article map(ResultSet rs, ContentActor actor, LocalDateTime now, List<ProductRef> products, boolean withBody)
            throws SQLException {
        LocalDateTime ends = DbTimes.fromDb(rs.getObject("ends_at"));
        return new Article(rs.getObject("id", UUID.class), rs.getString("category"), rs.getString("title"),
                rs.getString("slug"), rs.getString("excerpt"), rs.getString("author_name"), rs.getString("cover_image_url"),
                rs.getString("cover_image_public_id"), withBody ? rs.getString("body_html") : null, rs.getInt("reading_minutes"),
                rs.getString("seo_title"), rs.getString("seo_description"), rs.getBoolean("featured"),
                DbTimes.fromDb(rs.getObject("starts_at")), ends, products, ContentWorkflow.workflow(rs, now),
                ContentWorkflow.actions(actor, rs.getString("status"), ends, now), ContentWorkflow.campaign(rs),
                ContentWorkflow.stats(rs));
    }
}
