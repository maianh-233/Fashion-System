// Logic thuần cho trang quản lý nội dung trang khách (banner, giao diện mùa lễ hội): nhãn, form ↔ payload, kiểm tra.
import { SEASON_PRESETS, isHexColor, safeHref } from "../../../config/seasonalThemes.js";

export const CONTENT_STATUS = {
  DRAFT: { label: "Nháp", tone: "zinc" },
  PENDING_APPROVAL: { label: "Chờ duyệt", tone: "amber" },
  APPROVED: { label: "Đã duyệt", tone: "emerald" },
  REJECTED: { label: "Bị từ chối", tone: "rose" },
};

/** Giai đoạn của nội dung đã duyệt; backend tính từ thời gian, không lưu. */
export const CONTENT_PHASE = {
  UPCOMING: { label: "Sắp chạy", tone: "sky" },
  RUNNING: { label: "Đang hiển thị", tone: "emerald" },
  ENDED: { label: "Đã kết thúc", tone: "zinc" },
};

export const PLACEMENTS = {
  HOME_HERO: { label: "Banner chính trang chủ", hint: "Slide lớn đầu trang chủ. Ảnh ngang 1920×800, ảnh điện thoại 800×1000." },
  HOME_STRIP: { label: "Dải banner giữa trang chủ", hint: "Thẻ ảnh dưới mục Flash sale. Ảnh ngang 1200×400." },
  PROMOTION_PAGE: { label: "Trang ưu đãi", hint: "Thẻ ảnh đầu trang Ưu đãi. Ảnh ngang 1200×400." },
};

export const TEXT_TONES = {
  LIGHT: { label: "Chữ sáng (ảnh nền tối)" },
  DARK: { label: "Chữ tối (ảnh nền sáng)" },
};

const pad = (n) => String(n).padStart(2, "0");

/** Date → giá trị ô datetime-local theo giờ máy. */
export function toInputValue(date) {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
}

/** Giá trị từ API (LocalDateTime) → ô datetime-local. */
export const fromApiDateTime = (value) => (value ? String(value).slice(0, 16) : "");

export function formatDateTime(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  return date.toLocaleString("vi-VN", { day: "2-digit", month: "2-digit", year: "numeric", hour: "2-digit", minute: "2-digit" });
}

export function formatWindow(from, to) {
  return `${formatDateTime(from) || "…"} → ${formatDateTime(to) || "…"}`;
}

const text = (value) => String(value ?? "").trim();
const orNull = (value) => text(value) || null;

/** Mặc định: bắt đầu từ giờ tròn kế tiếp, chạy 14 ngày. */
function defaultWindow(now) {
  const start = new Date(now);
  start.setMinutes(0, 0, 0);
  start.setHours(start.getHours() + 1);
  const end = new Date(start);
  end.setDate(end.getDate() + 14);
  return { startsAt: toInputValue(start), endsAt: toInputValue(end) };
}

function validateWindow(form) {
  if (!form.startsAt || !form.endsAt) return "Chọn thời gian bắt đầu và kết thúc";
  if (form.endsAt <= form.startsAt) return "Thời gian kết thúc phải sau thời gian bắt đầu";
  return "";
}

function validateLink(link, field) {
  if (text(link) && !safeHref(link)) return `${field} phải bắt đầu bằng / (trang trong cửa hàng) hoặc https://`;
  return "";
}

// ------------------------------------------------------------------ banner

export function emptyBannerForm(now = new Date(), placement = "HOME_HERO") {
  return {
    placement, eyebrow: "", title: "", description: "", ctaLabel: "", linkUrl: "",
    image: null, mobileImage: null, textTone: "LIGHT", sortOrder: "0", ...defaultWindow(now),
  };
}

const imageOf = (url, publicId) => (url ? { url, publicId } : null);

export function bannerToForm(banner) {
  return {
    placement: banner.placement,
    eyebrow: banner.eyebrow || "",
    title: banner.title || "",
    description: banner.description || "",
    ctaLabel: banner.ctaLabel || "",
    linkUrl: banner.linkUrl || "",
    image: imageOf(banner.imageUrl, banner.imagePublicId),
    mobileImage: imageOf(banner.mobileImageUrl, banner.mobileImagePublicId),
    textTone: banner.textTone || "LIGHT",
    sortOrder: String(banner.sortOrder ?? 0),
    startsAt: fromApiDateTime(banner.startsAt),
    endsAt: fromApiDateTime(banner.endsAt),
  };
}

export function validateBannerForm(form) {
  if (!text(form.title)) return "Nhập tiêu đề banner";
  if (text(form.ctaLabel) && !text(form.linkUrl)) return "Nút bấm cần có đường dẫn";
  const sort = Number(form.sortOrder);
  if (!Number.isInteger(sort) || sort < 0 || sort > 999) return "Thứ tự hiển thị là số nguyên từ 0 đến 999";
  return validateLink(form.linkUrl, "Đường dẫn") || validateWindow(form);
}

export function bannerPayload(form) {
  return {
    placement: form.placement,
    eyebrow: orNull(form.eyebrow),
    title: text(form.title),
    description: orNull(form.description),
    ctaLabel: orNull(form.ctaLabel),
    linkUrl: orNull(form.linkUrl),
    imageUrl: form.image?.url || null,
    imagePublicId: form.image?.publicId || null,
    mobileImageUrl: form.mobileImage?.url || null,
    mobileImagePublicId: form.mobileImage?.publicId || null,
    textTone: form.textTone,
    sortOrder: Number(form.sortOrder) || 0,
    startsAt: form.startsAt,
    endsAt: form.endsAt,
  };
}

/** Form banner → slide của HeroSlider, để xem trước trong lúc soạn. */
export function bannerPreviewSlide(form) {
  return {
    id: "preview",
    eyebrow: text(form.eyebrow),
    title: text(form.title) || "Tiêu đề banner",
    description: text(form.description),
    image: form.image?.url || null,
    mobileImage: form.mobileImage?.url || null,
    link: text(form.linkUrl) || null,
    cta: text(form.ctaLabel) || null,
    tone: form.textTone,
  };
}

// ------------------------------------------------------------------ giao diện mùa lễ hội

export function emptyThemeForm(now = new Date(), preset = "TET") {
  const p = SEASON_PRESETS[preset];
  return {
    name: p.label, preset, customAccent: false, accentColor: p.accent, effect: p.effect,
    announcementText: p.announcement, announcementLink: "", decorImage: null, ...defaultWindow(now),
  };
}

/** Đổi preset: cập nhật các giá trị đang theo preset cũ, giữ phần người dùng đã tự sửa. */
export function applyPreset(form, preset) {
  const before = SEASON_PRESETS[form.preset];
  const next = SEASON_PRESETS[preset];
  if (!next) return form;
  return {
    ...form,
    preset,
    name: !text(form.name) || form.name === before?.label ? next.label : form.name,
    accentColor: form.customAccent ? form.accentColor : next.accent,
    effect: form.effect === before?.effect ? next.effect : form.effect,
    announcementText: !text(form.announcementText) || form.announcementText === before?.announcement
      ? next.announcement : form.announcementText,
  };
}

export function themeToForm(theme) {
  const preset = SEASON_PRESETS[theme.preset];
  return {
    name: theme.name || "",
    preset: theme.preset,
    customAccent: Boolean(theme.accentColor),
    accentColor: theme.accentColor || preset?.accent || "#d63a2f",
    effect: theme.effect || "NONE",
    announcementText: theme.announcementText || "",
    announcementLink: theme.announcementLink || "",
    decorImage: imageOf(theme.decorImageUrl, theme.decorImagePublicId),
    startsAt: fromApiDateTime(theme.startsAt),
    endsAt: fromApiDateTime(theme.endsAt),
  };
}

export function validateThemeForm(form) {
  if (!text(form.name)) return "Nhập tên giao diện";
  if (!SEASON_PRESETS[form.preset]) return "Chọn mẫu giao diện";
  if (form.customAccent && !isHexColor(form.accentColor)) return "Màu nhấn phải có dạng #RRGGBB";
  if (text(form.announcementLink) && !text(form.announcementText)) return "Đường dẫn cần đi kèm nội dung dải thông báo";
  return validateLink(form.announcementLink, "Đường dẫn thông báo") || validateWindow(form);
}

export function themePayload(form) {
  return {
    name: text(form.name),
    preset: form.preset,
    accentColor: form.customAccent ? form.accentColor.toLowerCase() : null,
    effect: form.effect,
    announcementText: orNull(form.announcementText),
    announcementLink: orNull(form.announcementLink),
    decorImageUrl: form.decorImage?.url || null,
    decorImagePublicId: form.decorImage?.publicId || null,
    startsAt: form.startsAt,
    endsAt: form.endsAt,
  };
}

/** Theme (từ API hoặc form) → dữ liệu xem trước giống API công khai. */
export function themePreviewData(source) {
  const payload = "customAccent" in source ? themePayload(source) : source;
  return {
    id: source.id || "preview",
    name: payload.name,
    preset: payload.preset,
    accentColor: payload.accentColor,
    effect: payload.effect,
    announcementText: payload.announcementText,
    announcementLink: payload.announcementLink,
    decorImageUrl: payload.decorImageUrl,
  };
}
