// Xem trước giao diện mùa lễ hội: admin ghi bản nháp vào localStorage rồi mở "/?seasonPreview=1" ở tab mới.
// Tab đó chép bản nháp sang sessionStorage để giữ khi chuyển trang; tab khác của khách không bị ảnh hưởng.

export const PREVIEW_PARAM = "seasonPreview";
const HANDOFF_KEY = "lunaria-season-preview";
const TAB_KEY = "lunaria-season-preview-tab";
const MAX_AGE_MS = 30 * 60 * 1000;

function parse(raw) {
  try {
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

/** Admin: lưu bản nháp theme để tab xem trước đọc. */
export function startSeasonPreview(theme, storage = window.localStorage) {
  storage.setItem(HANDOFF_KEY, JSON.stringify({ at: Date.now(), theme }));
}

/** Trang khách: theme xem trước của tab này, hoặc null. */
export function readSeasonPreview(search, { local = safeStorage("localStorage"), session = safeStorage("sessionStorage"), now = Date.now() } = {}) {
  if (!local || !session) return null;
  if (new URLSearchParams(search).has(PREVIEW_PARAM)) {
    const handoff = parse(local.getItem(HANDOFF_KEY));
    if (handoff?.theme && now - Number(handoff.at || 0) < MAX_AGE_MS) {
      session.setItem(TAB_KEY, JSON.stringify(handoff.theme));
      return handoff.theme;
    }
  }
  return parse(session.getItem(TAB_KEY));
}

export function clearSeasonPreview(session = safeStorage("sessionStorage")) {
  session?.removeItem(TAB_KEY);
}

function safeStorage(name) {
  try {
    return typeof window === "undefined" ? null : window[name];
  } catch {
    return null;
  }
}
