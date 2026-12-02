package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.content.ContentDtos.PublicArticle;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicArticleSummary;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicBanner;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicTheme;
import com.fashionsystem.fashion_system.content.ContentDtos.TrackRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Nội dung đã duyệt đang chạy cho trang khách hàng: công khai (GET /api/storefront/** là permitAll). */
@RestController
@RequestMapping("/api/storefront/content")
@RequiredArgsConstructor
public class StorefrontContentController {
    /** Cache ngắn ở trình duyệt: nội dung đổi theo lịch, trễ một phút là chấp nhận được. */
    private static final CacheControl SHORT = CacheControl.maxAge(60, TimeUnit.SECONDS).cachePublic();

    private final ContentBannerService banners;
    private final ContentThemeService themes;
    private final ContentArticleService articles;
    private final ContentStatsService stats;

    @GetMapping("/banners")
    public ResponseEntity<List<PublicBanner>> banners(@RequestParam String placement) {
        return ResponseEntity.ok().cacheControl(SHORT).body(banners.live(placement));
    }

    /** Giao diện mùa lễ hội đang chạy; 204 khi không có (trang khách dùng giao diện mặc định). */
    @GetMapping("/theme")
    public ResponseEntity<PublicTheme> theme() {
        return themes.live().map(t -> ResponseEntity.ok().cacheControl(SHORT).body(t))
                .orElseGet(() -> ResponseEntity.noContent().cacheControl(SHORT).build());
    }

    /** Bài viết đang hiển thị (chuyên mục NEWS | STYLING_TIPS, bỏ trống = tất cả). */
    @GetMapping("/articles")
    public ResponseEntity<Page<PublicArticleSummary>> articles(@RequestParam(required = false) String category,
                                                               @RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "9") int size) {
        PageRequest request = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 24));
        return ResponseEntity.ok().cacheControl(SHORT).body(articles.published(category, request));
    }

    /** Lượt xem / click từ trình duyệt (tối đa 20 sự kiện mỗi lần); công khai, chịu rate limit chung của /api. */
    @PostMapping("/events")
    public ResponseEntity<Void> events(@Valid @RequestBody TrackRequest request) {
        stats.record(request.events());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/articles/{slug}")
    public ResponseEntity<PublicArticle> article(@PathVariable String slug) {
        return ResponseEntity.ok().cacheControl(SHORT).body(articles.publishedBySlug(slug));
    }
}
