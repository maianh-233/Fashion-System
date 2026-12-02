package com.fashionsystem.fashion_system.content;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** DTO của module nội dung trang khách hàng (banner, giao diện mùa lễ hội, bài viết). */
public final class ContentDtos {
    private ContentDtos() {
    }

    /** Quyền của người đang xem, để giao diện ẩn / hiện nút. */
    public record Lookups(boolean canManage, boolean canPublish) {
    }

    /** Thao tác hợp lệ với một nội dung theo trạng thái và quyền hiện tại. */
    public record Actions(boolean edit, boolean submit, boolean withdraw, boolean approve, boolean reject,
                          boolean unpublish, boolean delete) {
    }

    /** Chiến dịch marketing gắn với nội dung (chỉ mã và tên, không kèm số liệu tài chính). */
    public record CampaignRef(UUID id, String code, String name) {
    }

    /** Tổng lượt xem / click từ trước tới nay của một nội dung. */
    public record Stats(long views, long clicks) {
    }

    /** Thông tin duyệt dùng chung cho banner và giao diện. */
    public record Workflow(String status, String phase, String createdByName, LocalDateTime createdAt, String updatedByName,
                           LocalDateTime updatedAt, String submittedByName, LocalDateTime submittedAt, String decidedByName,
                           LocalDateTime decidedAt, String decisionNote) {
    }

    // ------------------------------------------------------------------ banner

    public record Banner(UUID id, String placement, String eyebrow, String title, String description, String ctaLabel,
                         String linkUrl, String imageUrl, String imagePublicId, String mobileImageUrl,
                         String mobileImagePublicId, String textTone, int sortOrder, LocalDateTime startsAt,
                         LocalDateTime endsAt, Workflow workflow, Actions actions, CampaignRef campaign, Stats stats) {
    }

    public record BannerRequest(
            @NotBlank String placement,
            @Size(max = 80) String eyebrow,
            @NotBlank @Size(max = 150) String title,
            @Size(max = 500) String description,
            @Size(max = 40) String ctaLabel,
            @Size(max = 500) String linkUrl,
            @Size(max = 1000) String imageUrl,
            @Size(max = 500) String imagePublicId,
            @Size(max = 1000) String mobileImageUrl,
            @Size(max = 500) String mobileImagePublicId,
            String textTone,
            @Min(0) @Max(999) Integer sortOrder,
            @NotNull LocalDateTime startsAt,
            @NotNull LocalDateTime endsAt,
            UUID marketingCampaignId) {
    }

    // ------------------------------------------------------------------ giao diện mùa lễ hội

    public record Theme(UUID id, String name, String preset, String accentColor, String effect, String announcementText,
                        String announcementLink, String decorImageUrl, String decorImagePublicId, LocalDateTime startsAt,
                        LocalDateTime endsAt, Workflow workflow, Actions actions, CampaignRef campaign, Stats stats) {
    }

    public record ThemeRequest(
            @NotBlank @Size(max = 120) String name,
            @NotBlank String preset,
            @Size(max = 7) String accentColor,
            String effect,
            @Size(max = 200) String announcementText,
            @Size(max = 500) String announcementLink,
            @Size(max = 1000) String decorImageUrl,
            @Size(max = 500) String decorImagePublicId,
            @NotNull LocalDateTime startsAt,
            @NotNull LocalDateTime endsAt,
            UUID marketingCampaignId) {
    }

    // ------------------------------------------------------------------ bài viết

    /** Sản phẩm gắn với bài viết (gợi ý cuối bài hoặc nhúng trong nội dung). */
    public record ProductRef(UUID id, String name, String imageUrl, boolean active) {
    }

    public record Article(UUID id, String category, String title, String slug, String excerpt, String authorName,
                          String coverImageUrl, String coverImagePublicId, String bodyHtml, int readingMinutes,
                          String seoTitle, String seoDescription, boolean featured, LocalDateTime startsAt,
                          LocalDateTime endsAt, List<ProductRef> products, Workflow workflow, Actions actions,
                          CampaignRef campaign, Stats stats) {
    }

    public record ArticleRequest(
            @NotBlank String category,
            @NotBlank @Size(max = 200) String title,
            @Size(max = 160) String slug,
            @Size(max = 300) String excerpt,
            @Size(max = 100) String authorName,
            @Size(max = 1000) String coverImageUrl,
            @Size(max = 500) String coverImagePublicId,
            @Size(max = 200_000) String bodyHtml,
            @Size(max = 160) String seoTitle,
            @Size(max = 300) String seoDescription,
            Boolean featured,
            @NotNull LocalDateTime startsAt,
            LocalDateTime endsAt,
            @Size(max = 12) List<UUID> productIds,
            UUID marketingCampaignId) {
    }

    // ------------------------------------------------------------------ thao tác chung

    public record NoteRequest(@Size(max = 500) String note) {
    }

    public record ReasonRequest(@NotBlank @Size(max = 480) String reason) {
    }

    public record UploadedImage(String url, String publicId) {
    }

    // ------------------------------------------------------------------ chiến dịch và hiệu quả

    /** Chiến dịch có thể gắn nội dung (chưa hủy / bị từ chối, chưa kết thúc quá 30 ngày). */
    public record CampaignOption(UUID id, String code, String name, String status, LocalDateTime startsAt,
                                 LocalDateTime endsAt) {
    }

    /** Một dòng báo cáo hiệu quả: nội dung + lượt xem / click trong khoảng thời gian. */
    public record PerformanceRow(String type, UUID id, String title, String detail, String status, String phase,
                                 LocalDateTime startsAt, LocalDateTime endsAt, CampaignRef campaign, long views,
                                 long clicks) {
    }

    public record Performance(java.time.LocalDate from, java.time.LocalDate to, long views, long clicks,
                              List<PerformanceRow> rows) {
    }

    /** Sự kiện từ trang khách: type BANNER | THEME | ARTICLE, action VIEW | CLICK. */
    public record TrackEvent(@NotBlank String type, @NotNull UUID id, @NotBlank String action) {
    }

    public record TrackRequest(@NotNull @Size(max = 20) List<@jakarta.validation.Valid TrackEvent> events) {
    }

    // ------------------------------------------------------------------ trang khách (công khai)

    public record PublicBanner(UUID id, String placement, String eyebrow, String title, String description,
                               String ctaLabel, String linkUrl, String imageUrl, String mobileImageUrl, String textTone) {
    }

    public record PublicArticleSummary(UUID id, String category, String title, String slug, String excerpt,
                                       String authorName, String coverImageUrl, int readingMinutes, boolean featured,
                                       LocalDateTime publishedAt) {
    }

    /** Bài viết cho trang khách: nội dung đã lọc, sản phẩm gợi ý (id theo thứ tự), bài liên quan cùng chuyên mục. */
    public record PublicArticle(UUID id, String category, String title, String slug, String excerpt, String authorName,
                                String coverImageUrl, String bodyHtml, int readingMinutes, String seoTitle,
                                String seoDescription, LocalDateTime publishedAt, List<UUID> productIds,
                                List<PublicArticleSummary> related) {
    }

    public record PublicTheme(UUID id, String name, String preset, String accentColor, String effect,
                              String announcementText, String announcementLink, String decorImageUrl,
                              LocalDateTime endsAt) {
    }
}
