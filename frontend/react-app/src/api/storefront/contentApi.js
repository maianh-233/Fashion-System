import { requestPublic } from "../http/publicRequest.js";

const ROOT = "/api/storefront/content";

/** Nội dung đã duyệt đang chạy trên trang khách (công khai). */
export const storefrontContentApi = {
  /** Banner của một vị trí: HOME_HERO | HOME_STRIP | PROMOTION_PAGE, theo thứ tự hiển thị. */
  banners: (placement, options = {}) => requestPublic(`${ROOT}/banners?placement=${encodeURIComponent(placement)}`, options),
  /** Giao diện mùa lễ hội đang chạy, hoặc null (204) khi không có. */
  theme: (options = {}) => requestPublic(`${ROOT}/theme`, options),
  /** Bài viết đang hiển thị: {content, page}; category NEWS | STYLING_TIPS hoặc bỏ trống. */
  articles: ({ category, page = 0, size = 9 } = {}, options = {}) => {
    const query = new URLSearchParams({ page: String(page), size: String(size) });
    if (category) query.set("category", category);
    return requestPublic(`${ROOT}/articles?${query}`, options);
  },
  /** Chi tiết bài theo slug: nội dung đã lọc, productIds gợi ý, related cùng chuyên mục. */
  article: (slug, options = {}) => requestPublic(`${ROOT}/articles/${encodeURIComponent(slug)}`, options),
};
