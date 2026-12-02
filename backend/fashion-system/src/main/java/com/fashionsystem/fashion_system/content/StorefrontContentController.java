package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.content.ContentDtos.PublicBanner;
import com.fashionsystem.fashion_system.content.ContentDtos.PublicTheme;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
}
