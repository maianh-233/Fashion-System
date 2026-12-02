import { requestAdmin } from "../http/adminSession.js";

const BASE = "/api/admin/content";

function qs(params = {}) {
  const query = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value === undefined || value === null || value === "") return;
    query.set(key, String(value));
  });
  const text = query.toString();
  return text ? `?${text}` : "";
}

/** Thao tác duyệt chung cho một loại nội dung ("banners" | "themes"). */
function resource(kind) {
  const path = `${BASE}/${kind}`;
  return {
    list: (params = {}, options = {}) => requestAdmin(`${path}${qs(params)}`, options),
    detail: (id, options = {}) => requestAdmin(`${path}/${id}`, options),
    create: (body) => requestAdmin(path, { method: "POST", body }),
    update: (id, body) => requestAdmin(`${path}/${id}`, { method: "PUT", body }),
    submit: (id) => requestAdmin(`${path}/${id}/submit`, { method: "POST" }),
    withdraw: (id) => requestAdmin(`${path}/${id}/withdraw`, { method: "POST" }),
    approve: (id, note) => requestAdmin(`${path}/${id}/approve`, { method: "POST", body: { note: note || null } }),
    reject: (id, reason) => requestAdmin(`${path}/${id}/reject`, { method: "POST", body: { reason } }),
    unpublish: (id, reason) => requestAdmin(`${path}/${id}/unpublish`, { method: "POST", body: { reason } }),
    remove: (id) => requestAdmin(`${path}/${id}`, { method: "DELETE" }),
  };
}

/** Nội dung trang khách hàng: banner và giao diện mùa lễ hội (quyền CONTENT_VIEW / MANAGE / PUBLISH). */
export const contentApi = {
  lookups: (options = {}) => requestAdmin(`${BASE}/lookups`, options),
  /** Tải ảnh lên trước khi lưu form; trả về {url, publicId}. kind: "BANNER" | "THEME" | "ARTICLE". */
  uploadImage: (kind, file) => {
    const body = new FormData();
    body.append("file", file);
    return requestAdmin(`${BASE}/images${qs({ kind })}`, { method: "POST", body });
  },
  banners: resource("banners"),
  themes: resource("themes"),
  articles: resource("articles"),
  /** Chiến dịch marketing có thể gắn nội dung: [{id, code, name, status, startsAt, endsAt}]. */
  campaigns: (options = {}) => requestAdmin(`${BASE}/campaigns`, options),
  /** Hiệu quả trong khoảng ngày: {from, to, views, clicks, rows[]}; type BANNER | THEME | ARTICLE. */
  performance: (params = {}, options = {}) => requestAdmin(`${BASE}/performance${qs(params)}`, options),
  /** Nội dung gắn với một chiến dịch marketing, kèm tổng lượt xem / click. */
  byCampaign: (campaignId, options = {}) => requestAdmin(`${BASE}/by-campaign/${campaignId}`, options),
};
