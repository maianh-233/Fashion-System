// Logic thuần cho trang quản lý nội dung trang khách (banner, giao diện mùa lễ hội, bài viết): nhãn, form ↔ payload, kiểm tra.
import { SEASON_PRESETS, isHexColor, safeHref } from "../../../config/seasonalThemes.js";
import { isSlug, slugify } from "../../../config/articleCategories.js";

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

// ------------------------------------------------------------------ hiệu quả

export const CONTENT_TYPES = {
  BANNER: { label: "Banner", views: "Lượt hiển thị", clicks: "Lượt bấm" },
  THEME: { label: "Giao diện mùa", views: "Phiên xem", clicks: "Bấm dải thông báo" },
  ARTICLE: { label: "Bài viết", views: "Lượt đọc", clicks: "Bấm sang sản phẩm" },
};

/** Tỉ lệ click / xem dạng "4,5%"; chưa có lượt xem thì "—". */
export function formatCtr(clicks, views) {
  const v = Number(views) || 0;
  if (v <= 0) return "—";
  const pct = (Number(clicks) || 0) * 100 / v;
  return `${pct.toLocaleString("vi-VN", { maximumFractionDigits: pct < 10 ? 1 : 0 })}%`;
}

export const formatCount = (n) => (Number(n) || 0).toLocaleString("vi-VN");

/** Khoảng ngày [from, to] dạng yyyy-MM-dd kết thúc hôm nay, dài {@code days} ngày. */
export function lastDays(days, today = new Date()) {
  const end = new Date(today);
  const start = new Date(today);
  start.setDate(start.getDate() - (days - 1));
  const iso = (d) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  return { from: iso(start), to: iso(end) };
}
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
    image: null, mobileImage: null, textTone: "LIGHT", sortOrder: "0", campaignId: "", ...defaultWindow(now),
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
    campaignId: banner.campaign?.id || "",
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
    marketingCampaignId: form.campaignId || null,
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
    announcementText: p.announcement, announcementLink: "", decorImage: null, campaignId: "", ...defaultWindow(now),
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
    campaignId: theme.campaign?.id || "",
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
    marketingCampaignId: form.campaignId || null,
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

// ------------------------------------------------------------------ bài viết

export function emptyArticleForm(now = new Date(), category = "STYLING_TIPS") {
  const start = new Date(now);
  start.setSeconds(0, 0);
  return {
    category, title: "", slug: "", slugTouched: false, excerpt: "", authorName: "", cover: null, bodyHtml: "",
    seoTitle: "", seoDescription: "", featured: false, startsAt: toInputValue(start), endsAt: "", products: [], campaignId: "",
  };
}

export function articleToForm(article) {
  return {
    category: article.category,
    title: article.title || "",
    slug: article.slug || "",
    slugTouched: true,
    excerpt: article.excerpt || "",
    authorName: article.authorName || "",
    cover: imageOf(article.coverImageUrl, article.coverImagePublicId),
    bodyHtml: article.bodyHtml || "",
    seoTitle: article.seoTitle || "",
    seoDescription: article.seoDescription || "",
    featured: Boolean(article.featured),
    startsAt: fromApiDateTime(article.startsAt),
    endsAt: fromApiDateTime(article.endsAt),
    products: (article.products || []).map((p) => ({ id: p.id, name: p.name, imageUrl: p.imageUrl })),
    campaignId: article.campaign?.id || "",
  };
}

/** Văn bản thuần của HTML (đếm độ dài nội dung, không cần DOM). */
export function htmlText(html) {
  return String(html || "").replace(/<[^>]*>/g, " ").replace(/&nbsp;/g, " ").replace(/\s+/g, " ").trim();
}

export function validateArticleForm(form) {
  if (!text(form.title)) return "Nhập tiêu đề bài viết";
  if (text(form.slug) && !isSlug(text(form.slug))) return "Đường dẫn chỉ gồm chữ thường không dấu, số và dấu gạch ngang";
  if (!form.startsAt) return "Chọn thời gian đăng";
  if (form.endsAt && form.endsAt <= form.startsAt) return "Thời gian ẩn bài phải sau thời gian đăng";
  if (form.products.length > 12) return "Tối đa 12 sản phẩm gợi ý";
  return "";
}

export function articlePayload(form) {
  return {
    category: form.category,
    title: text(form.title),
    slug: orNull(form.slug),
    excerpt: orNull(form.excerpt),
    authorName: orNull(form.authorName),
    coverImageUrl: form.cover?.url || null,
    coverImagePublicId: form.cover?.publicId || null,
    bodyHtml: form.bodyHtml || "",
    seoTitle: orNull(form.seoTitle),
    seoDescription: orNull(form.seoDescription),
    featured: Boolean(form.featured),
    startsAt: form.startsAt,
    endsAt: form.endsAt || null,
    productIds: form.products.map((p) => p.id),
    marketingCampaignId: form.campaignId || null,
  };
}

/** Đổi tiêu đề: slug tự theo tiêu đề cho tới khi người dùng tự sửa slug. */
export function withTitle(form, title) {
  return { ...form, title, slug: form.slugTouched ? form.slug : slugify(title) };
}
