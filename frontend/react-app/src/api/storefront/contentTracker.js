import { API_BASE_URL } from "../http/query.js";

// Ghi nhận lượt xem / click nội dung CMS (banner, giao diện mùa, bài viết) để báo cáo hiệu quả.
// - Lượt xem chỉ gửi một lần mỗi phiên cho mỗi nội dung (sessionStorage), click thì gửi mỗi lần bấm.
// - Gom sự kiện và gửi theo lô sau ~2 giây hoặc khi rời trang (fetch keepalive); lỗi mạng bỏ qua, không ảnh hưởng khách.
// - Không ghi khi đang xem trước giao diện (admin) hoặc với nội dung không phải id thật.

const SEEN_KEY = "lunaria-content-seen";
const FLUSH_MS = 2000;
const MAX_BATCH = 20;
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const TYPES = new Set(["BANNER", "THEME", "ARTICLE"]);

let queue = [];
let timer = null;
let disabled = false;

/** Tắt ghi nhận cho cả phiên (chế độ xem trước của admin). */
export function disableContentTracking() {
  disabled = true;
  queue = [];
}

function seenSet() {
  try {
    return new Set(JSON.parse(window.sessionStorage.getItem(SEEN_KEY) || "[]"));
  } catch {
    return new Set();
  }
}

function markSeen(key) {
  try {
    const seen = seenSet();
    seen.add(key);
    window.sessionStorage.setItem(SEEN_KEY, JSON.stringify([...seen].slice(-300)));
  } catch {
    // Không lưu được thì có thể đếm trùng trong phiên — chấp nhận.
  }
}

/** Sự kiện hợp lệ và chưa ghi (với VIEW) thì trả về bản ghi để đưa vào hàng đợi; ngược lại null. */
export function acceptEvent(type, id, action, seen) {
  if (!TYPES.has(type) || !UUID.test(String(id || "")) || (action !== "VIEW" && action !== "CLICK")) return null;
  if (action === "VIEW" && seen.has(`${type}:${id}`)) return null;
  return { type, id, action };
}

export function flushContentEvents() {
  if (timer) {
    clearTimeout(timer);
    timer = null;
  }
  while (queue.length > 0) {
    const events = queue.splice(0, MAX_BATCH);
    try {
      fetch(`${API_BASE_URL}/api/storefront/content/events`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ events }),
        keepalive: true,
      }).catch(() => {});
    } catch {
      // fetch không có (môi trường test) — bỏ qua.
    }
  }
}

export function trackContent(type, id, action = "VIEW") {
  if (disabled || typeof window === "undefined") return;
  const event = acceptEvent(type, id, action, action === "VIEW" ? seenSet() : new Set());
  if (!event) return;
  if (action === "VIEW") markSeen(`${type}:${id}`);
  queue.push(event);
  if (queue.length >= MAX_BATCH) flushContentEvents();
  else if (!timer) timer = setTimeout(flushContentEvents, FLUSH_MS);
}

if (typeof window !== "undefined") {
  window.addEventListener("pagehide", flushContentEvents);
  document.addEventListener("visibilitychange", () => {
    if (document.visibilityState === "hidden") flushContentEvents();
  });
}
