import { PREVIEW_PARAM, startSeasonPreview } from "../../../components/customer/seasonPreview.js";

/** Mở trang chủ khách ở tab mới với giao diện xem trước (chưa duyệt, khách khác không thấy). */
export function openThemePreview(theme) {
  startSeasonPreview(theme);
  window.open(`/?${PREVIEW_PARAM}=1`, "_blank");
}
