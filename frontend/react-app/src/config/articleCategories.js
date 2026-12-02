// Chuyên mục bài viết, dùng chung cho trang khách và trang admin.

export const ARTICLE_CATEGORIES = {
  NEWS: { label: "Tin tức thời trang", short: "Tin tức", description: "Xu hướng, bộ sưu tập mới và câu chuyện thương hiệu." },
  STYLING_TIPS: { label: "Mẹo phối đồ", short: "Mẹo phối đồ", description: "Gợi ý mix & match cho từng dịp, từng dáng người." },
};

/** "Mẹo phối đồ mùa Đông 2027!" → "meo-phoi-do-mua-dong-2027" (khớp ArticleHtml.slugify ở backend). */
export function slugify(text) {
  return String(text || "")
    .normalize("NFD")
    .replace(/\p{M}+/gu, "")
    .replace(/đ/g, "d")
    .replace(/Đ/g, "D")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 120)
    .replace(/-+$/g, "");
}

export const isSlug = (value) => /^[a-z0-9]+(-[a-z0-9]+)*$/.test(String(value || ""));

/** Ngày đăng dạng "02 tháng 12, 2026". */
export function formatArticleDate(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  return date.toLocaleDateString("vi-VN", { day: "2-digit", month: "long", year: "numeric" });
}

/** Id sản phẩm được nhúng trong HTML bài viết, theo thứ tự xuất hiện, không trùng. */
export function embeddedProductIds(html) {
  const ids = [];
  const re = /data-product-card="([0-9a-fA-F-]{36})"/g;
  let match;
  while ((match = re.exec(String(html || ""))) !== null) {
    if (!ids.includes(match[1])) ids.push(match[1]);
  }
  return ids;
}

/**
 * Tách HTML bài viết tại các khung thẻ sản phẩm: [{type:"html", html}, {type:"product", id}, …]. Thẻ sản phẩm là node
 * khối cấp cao nhất của trình soạn nên mỗi đoạn HTML vẫn đóng mở thẻ đầy đủ.
 */
export function splitArticleHtml(html) {
  const parts = [];
  const re = /<div data-product-card="([0-9a-fA-F-]{36})"><\/div>/g;
  const source = String(html || "");
  let last = 0;
  let match;
  while ((match = re.exec(source)) !== null) {
    if (match.index > last) parts.push({ type: "html", html: source.slice(last, match.index) });
    parts.push({ type: "product", id: match[1] });
    last = re.lastIndex;
  }
  if (last < source.length) parts.push({ type: "html", html: source.slice(last) });
  return parts;
}
