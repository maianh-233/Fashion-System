import { requestPublic } from "../http/publicRequest.js";

const ROOT = "/api/storefront/content";

/** Nội dung đã duyệt đang chạy trên trang khách (công khai). */
export const storefrontContentApi = {
  /** Banner của một vị trí: HOME_HERO | HOME_STRIP | PROMOTION_PAGE, theo thứ tự hiển thị. */
  banners: (placement, options = {}) => requestPublic(`${ROOT}/banners?placement=${encodeURIComponent(placement)}`, options),
  /** Giao diện mùa lễ hội đang chạy, hoặc null (204) khi không có. */
  theme: (options = {}) => requestPublic(`${ROOT}/theme`, options),
};
