package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.content.ContentDtos.Article;
import com.fashionsystem.fashion_system.content.ContentDtos.ArticleRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.Banner;
import com.fashionsystem.fashion_system.content.ContentDtos.CampaignOption;
import com.fashionsystem.fashion_system.content.ContentDtos.Performance;
import com.fashionsystem.fashion_system.content.ContentDtos.PerformanceRow;
import com.fashionsystem.fashion_system.content.ContentDtos.BannerRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.Lookups;
import com.fashionsystem.fashion_system.content.ContentDtos.NoteRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.ReasonRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.Theme;
import com.fashionsystem.fashion_system.content.ContentDtos.ThemeRequest;
import com.fashionsystem.fashion_system.content.ContentDtos.UploadedImage;
import com.fashionsystem.fashion_system.security.Permissions;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Nội dung trang khách hàng: banner, giao diện mùa lễ hội và bài viết. CONTENT_MANAGE soạn / gửi duyệt / gỡ;
 * CONTENT_PUBLISH duyệt (kể cả duyệt thẳng từ Nháp), từ chối và gỡ. Trạng thái kiểm tra trong {@link ContentWorkflow}.
 */
@RestController
@RequestMapping("/api/admin/content")
@RequiredArgsConstructor
@PreAuthorize("principal instanceof T(com.fashionsystem.fashion_system.security.AuthenticatedUser)")
public class ContentAdminController {
    private static final String READ = "hasAnyAuthority('" + Permissions.CONTENT_VIEW + "', '" + Permissions.CONTENT_MANAGE
            + "', '" + Permissions.CONTENT_PUBLISH + "')";
    private static final String MANAGE = "hasAuthority('" + Permissions.CONTENT_MANAGE + "')";
    private static final String PUBLISH = "hasAuthority('" + Permissions.CONTENT_PUBLISH + "')";
    /** Trang chi tiết chiến dịch marketing cũng hiện nội dung đã gắn, nên người xem chiến dịch được đọc. */
    private static final String READ_OR_CAMPAIGN = "hasAnyAuthority('" + Permissions.CONTENT_VIEW + "', '" + Permissions.CONTENT_MANAGE
            + "', '" + Permissions.CONTENT_PUBLISH + "', '" + Permissions.MARKETING_CAMPAIGN_VIEW + "', '"
            + Permissions.MARKETING_CAMPAIGN_MANAGE + "', '" + Permissions.MARKETING_CAMPAIGN_APPROVE + "')";
    private static final String MANAGE_OR_PUBLISH = "hasAnyAuthority('" + Permissions.CONTENT_MANAGE + "', '"
            + Permissions.CONTENT_PUBLISH + "')";

    private final ContentBannerService banners;
    private final ContentThemeService themes;
    private final ContentArticleService articles;
    private final ContentStatsService stats;
    private final ContentImages images;

    @GetMapping("/lookups")
    @PreAuthorize(READ)
    public Lookups lookups(Authentication auth) {
        ContentActor actor = ContentActor.of(auth);
        return new Lookups(actor.canManage(), actor.canPublish());
    }

    /** Chiến dịch marketing có thể gắn nội dung (mã, tên, trạng thái, thời gian — không kèm tài chính). */
    @GetMapping("/campaigns")
    @PreAuthorize(READ)
    public List<CampaignOption> campaigns() {
        return stats.campaignOptions();
    }

    /** Hiệu quả nội dung trong khoảng ngày (mặc định 30 ngày gần nhất). */
    @GetMapping("/performance")
    @PreAuthorize(READ)
    public Performance performance(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                   @RequestParam(required = false) String type,
                                   @RequestParam(required = false) UUID campaignId) {
        return stats.performance(from, to, type, campaignId);
    }

    /** Nội dung gắn với một chiến dịch marketing, kèm tổng lượt xem / click. */
    @GetMapping("/by-campaign/{campaignId}")
    @PreAuthorize(READ_OR_CAMPAIGN)
    public List<PerformanceRow> byCampaign(@PathVariable UUID campaignId) {
        return stats.forCampaign(campaignId);
    }

    @PostMapping(path = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(MANAGE)
    public UploadedImage upload(@RequestParam String kind, @RequestPart("file") MultipartFile file) {
        return images.upload(kind, file);
    }

    // ------------------------------------------------------------------ banner

    @GetMapping("/banners")
    @PreAuthorize(READ)
    public Page<Banner> banners(Authentication auth, @RequestParam(required = false) String placement,
                                @RequestParam(required = false) String status, @RequestParam(required = false) String phase,
                                @RequestParam(required = false) String q, @PageableDefault(size = 20) Pageable pageable) {
        return banners.list(ContentActor.of(auth), placement, status, phase, q, pageable);
    }

    @GetMapping("/banners/{id}")
    @PreAuthorize(READ)
    public Banner banner(Authentication auth, @PathVariable UUID id) {
        return banners.detail(ContentActor.of(auth), id);
    }

    @PostMapping("/banners")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(MANAGE)
    public Banner createBanner(Authentication auth, @Valid @RequestBody BannerRequest request) {
        return banners.create(ContentActor.of(auth), request);
    }

    @PutMapping("/banners/{id}")
    @PreAuthorize(MANAGE)
    public Banner updateBanner(Authentication auth, @PathVariable UUID id, @Valid @RequestBody BannerRequest request) {
        return banners.update(ContentActor.of(auth), id, request);
    }

    @PostMapping("/banners/{id}/submit")
    @PreAuthorize(MANAGE)
    public Banner submitBanner(Authentication auth, @PathVariable UUID id) {
        return banners.submit(ContentActor.of(auth), id);
    }

    @PostMapping("/banners/{id}/withdraw")
    @PreAuthorize(MANAGE)
    public Banner withdrawBanner(Authentication auth, @PathVariable UUID id) {
        return banners.withdraw(ContentActor.of(auth), id);
    }

    @PostMapping("/banners/{id}/approve")
    @PreAuthorize(PUBLISH)
    public Banner approveBanner(Authentication auth, @PathVariable UUID id,
                                @Valid @RequestBody(required = false) NoteRequest request) {
        return banners.approve(ContentActor.of(auth), id, request == null ? null : request.note());
    }

    @PostMapping("/banners/{id}/reject")
    @PreAuthorize(PUBLISH)
    public Banner rejectBanner(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ReasonRequest request) {
        return banners.reject(ContentActor.of(auth), id, request.reason());
    }

    @PostMapping("/banners/{id}/unpublish")
    @PreAuthorize(MANAGE_OR_PUBLISH)
    public Banner unpublishBanner(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ReasonRequest request) {
        return banners.unpublish(ContentActor.of(auth), id, request.reason());
    }

    @DeleteMapping("/banners/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(MANAGE)
    public void deleteBanner(@PathVariable UUID id) {
        banners.delete(id);
    }

    // ------------------------------------------------------------------ giao diện mùa lễ hội

    @GetMapping("/themes")
    @PreAuthorize(READ)
    public Page<Theme> themes(Authentication auth, @RequestParam(required = false) String status,
                              @RequestParam(required = false) String phase, @RequestParam(required = false) String q,
                              @PageableDefault(size = 20) Pageable pageable) {
        return themes.list(ContentActor.of(auth), status, phase, q, pageable);
    }

    @GetMapping("/themes/{id}")
    @PreAuthorize(READ)
    public Theme theme(Authentication auth, @PathVariable UUID id) {
        return themes.detail(ContentActor.of(auth), id);
    }

    @PostMapping("/themes")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(MANAGE)
    public Theme createTheme(Authentication auth, @Valid @RequestBody ThemeRequest request) {
        return themes.create(ContentActor.of(auth), request);
    }

    @PutMapping("/themes/{id}")
    @PreAuthorize(MANAGE)
    public Theme updateTheme(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ThemeRequest request) {
        return themes.update(ContentActor.of(auth), id, request);
    }

    @PostMapping("/themes/{id}/submit")
    @PreAuthorize(MANAGE)
    public Theme submitTheme(Authentication auth, @PathVariable UUID id) {
        return themes.submit(ContentActor.of(auth), id);
    }

    @PostMapping("/themes/{id}/withdraw")
    @PreAuthorize(MANAGE)
    public Theme withdrawTheme(Authentication auth, @PathVariable UUID id) {
        return themes.withdraw(ContentActor.of(auth), id);
    }

    @PostMapping("/themes/{id}/approve")
    @PreAuthorize(PUBLISH)
    public Theme approveTheme(Authentication auth, @PathVariable UUID id,
                              @Valid @RequestBody(required = false) NoteRequest request) {
        return themes.approve(ContentActor.of(auth), id, request == null ? null : request.note());
    }

    @PostMapping("/themes/{id}/reject")
    @PreAuthorize(PUBLISH)
    public Theme rejectTheme(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ReasonRequest request) {
        return themes.reject(ContentActor.of(auth), id, request.reason());
    }

    @PostMapping("/themes/{id}/unpublish")
    @PreAuthorize(MANAGE_OR_PUBLISH)
    public Theme unpublishTheme(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ReasonRequest request) {
        return themes.unpublish(ContentActor.of(auth), id, request.reason());
    }

    @DeleteMapping("/themes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(MANAGE)
    public void deleteTheme(@PathVariable UUID id) {
        themes.delete(id);
    }

    // ------------------------------------------------------------------ bài viết

    @GetMapping("/articles")
    @PreAuthorize(READ)
    public Page<Article> articles(Authentication auth, @RequestParam(required = false) String category,
                                  @RequestParam(required = false) String status, @RequestParam(required = false) String phase,
                                  @RequestParam(required = false) String q, @PageableDefault(size = 20) Pageable pageable) {
        return articles.list(ContentActor.of(auth), category, status, phase, q, pageable);
    }

    @GetMapping("/articles/{id}")
    @PreAuthorize(READ)
    public Article article(Authentication auth, @PathVariable UUID id) {
        return articles.detail(ContentActor.of(auth), id);
    }

    @PostMapping("/articles")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(MANAGE)
    public Article createArticle(Authentication auth, @Valid @RequestBody ArticleRequest request) {
        return articles.create(ContentActor.of(auth), request);
    }

    @PutMapping("/articles/{id}")
    @PreAuthorize(MANAGE)
    public Article updateArticle(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ArticleRequest request) {
        return articles.update(ContentActor.of(auth), id, request);
    }

    @PostMapping("/articles/{id}/submit")
    @PreAuthorize(MANAGE)
    public Article submitArticle(Authentication auth, @PathVariable UUID id) {
        return articles.submit(ContentActor.of(auth), id);
    }

    @PostMapping("/articles/{id}/withdraw")
    @PreAuthorize(MANAGE)
    public Article withdrawArticle(Authentication auth, @PathVariable UUID id) {
        return articles.withdraw(ContentActor.of(auth), id);
    }

    @PostMapping("/articles/{id}/approve")
    @PreAuthorize(PUBLISH)
    public Article approveArticle(Authentication auth, @PathVariable UUID id,
                                  @Valid @RequestBody(required = false) NoteRequest request) {
        return articles.approve(ContentActor.of(auth), id, request == null ? null : request.note());
    }

    @PostMapping("/articles/{id}/reject")
    @PreAuthorize(PUBLISH)
    public Article rejectArticle(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ReasonRequest request) {
        return articles.reject(ContentActor.of(auth), id, request.reason());
    }

    @PostMapping("/articles/{id}/unpublish")
    @PreAuthorize(MANAGE_OR_PUBLISH)
    public Article unpublishArticle(Authentication auth, @PathVariable UUID id, @Valid @RequestBody ReasonRequest request) {
        return articles.unpublish(ContentActor.of(auth), id, request.reason());
    }

    @DeleteMapping("/articles/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize(MANAGE)
    public void deleteArticle(@PathVariable UUID id) {
        articles.delete(id);
    }
}
