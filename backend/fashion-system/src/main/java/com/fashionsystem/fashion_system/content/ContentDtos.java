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

    /** Thông tin duyệt dùng chung cho banner và giao diện. */
    public record Workflow(String status, String phase, String createdByName, LocalDateTime createdAt, String updatedByName,
                           LocalDateTime updatedAt, String submittedByName, LocalDateTime submittedAt, String decidedByName,
                           LocalDateTime decidedAt, String decisionNote) {
    }

    // ------------------------------------------------------------------ banner

    public record Banner(UUID id, String placement, String eyebrow, String title, String description, String ctaLabel,
                         String linkUrl, String imageUrl, String imagePublicId, String mobileImageUrl,
                         String mobileImagePublicId, String textTone, int sortOrder, LocalDateTime startsAt,
                         LocalDateTime endsAt, Workflow workflow, Actions actions) {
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
            @NotNull LocalDateTime endsAt) {
    }

    // ------------------------------------------------------------------ giao diện mùa lễ hội

    public record Theme(UUID id, String name, String preset, String accentColor, String effect, String announcementText,
                        String announcementLink, String decorImageUrl, String decorImagePublicId, LocalDateTime startsAt,
                        LocalDateTime endsAt, Workflow workflow, Actions actions) {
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
            @NotNull LocalDateTime endsAt) {
    }

    // ------------------------------------------------------------------ bài viết

    /** Sản phẩm gắn với bài viết (gợi ý cuối bài hoặc nhúng trong nội dung). */
    public record ProductRef(UUID id, String name, String imageUrl, boolean active) {
    }

    public record Article(UUID id, String category, String title, String slug, String excerpt, String authorName,
                          String coverImageUrl, String coverImagePublicId, String bodyHtml, int readingMinutes,
                          String seoTitle, String seoDescription, boolean featured, LocalDateTime startsAt,
                          LocalDateTime endsAt, List<ProductRef> products, Workflow workflow, Actions actions) {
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
            @Size(max = 12) List<UUID> productIds) {
    }

    // ------------------------------------------------------------------ thao tác chung

    public record NoteRequest(@Size(max = 500) String note) {
    }

    public record ReasonRequest(@NotBlank @Size(max = 480) String reason) {
    }

    public record UploadedImage(String url, String publicId) {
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
