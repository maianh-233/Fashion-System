package com.fashionsystem.fashion_system.content;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.UUID;

/** DTO của module nội dung trang khách hàng (banner, giao diện mùa lễ hội). */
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

    public record PublicTheme(UUID id, String name, String preset, String accentColor, String effect,
                              String announcementText, String announcementLink, String decorImageUrl,
                              LocalDateTime endsAt) {
    }
}
