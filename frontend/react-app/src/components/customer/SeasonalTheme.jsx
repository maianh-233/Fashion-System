import { useContext, useEffect, useMemo, useState } from "react";
import "./storefrontContent.css";
import { Link } from "react-router-dom";
import { X } from "lucide-react";
import { storefrontContentApi } from "../../api/storefront/contentApi";
import { resolveSeason, safeHref, seasonCss } from "../../config/seasonalThemes";
import { clearSeasonPreview, readSeasonPreview } from "./seasonPreview";
import { SeasonContext } from "./seasonContext";


const DISMISS_KEY = "lunaria-season-bar-dismissed";

/**
 * Giao diện theo mùa lễ hội cho trang khách: tải theme đã duyệt đang chạy (hoặc bản xem trước của admin),
 * gán biến màu cho .customer-shell, hiện dải thông báo và hiệu ứng trang trí. Lỗi API thì giữ giao diện mặc định.
 */
export function SeasonalThemeProvider({ children }) {
  const [preview] = useState(() => readSeasonPreview(window.location.search));
  const [live, setLive] = useState(null);

  useEffect(() => {
    if (preview) return undefined;
    const controller = new AbortController();
    storefrontContentApi.theme({ signal: controller.signal })
      .then((theme) => setLive(theme))
      .catch(() => {});
    return () => controller.abort();
  }, [preview]);

  const season = useMemo(() => resolveSeason(preview || live), [preview, live]);
  const value = useMemo(() => ({ season, preview: Boolean(preview) }), [season, preview]);
  return <SeasonContext.Provider value={value}>{children}</SeasonContext.Provider>;
}

/** Biến màu + dải xem trước + dải thông báo; đặt ngay đầu .customer-shell. */
export function SeasonalChrome() {
  const context = useContext(SeasonContext);
  const season = context?.season;
  const [dismissed, setDismissed] = useState(() => {
    try {
      return window.sessionStorage.getItem(DISMISS_KEY);
    } catch {
      return null;
    }
  });
  if (!season) return null;
  const link = safeHref(season.announcementLink);
  const showBar = season.announcementText && dismissed !== season.id;

  const dismiss = () => {
    setDismissed(season.id);
    try {
      window.sessionStorage.setItem(DISMISS_KEY, season.id);
    } catch {
      // Không lưu được thì chỉ ẩn trong lần xem này.
    }
  };

  return (
    <>
      <style>{seasonCss(season.accent)}</style>
      {context.preview && (
        <div className="season-preview-bar" role="status">
          <span>Đang xem trước giao diện “{season.name}” — khách hàng chưa thấy thay đổi này.</span>
          <button type="button" onClick={() => { clearSeasonPreview(); window.location.assign("/"); }}>Thoát xem trước</button>
        </div>
      )}
      {showBar && (
        <div className="season-bar">
          {link
            ? (link.external
              ? <a href={link.href} target="_blank" rel="noopener noreferrer">{season.announcementText}</a>
              : <Link to={link.href}>{season.announcementText}</Link>)
            : <span>{season.announcementText}</span>}
          <button type="button" className="season-bar__close" onClick={dismiss} aria-label="Ẩn thông báo">
            <X size={14} aria-hidden="true" />
          </button>
        </div>
      )}
      <SeasonEffect effect={season.effect} />
    </>
  );
}

/** Số hạt và vị trí cố định (không random mỗi lần render) để hiệu ứng ổn định. */
const PARTICLES = Array.from({ length: 16 }, (_, i) => ({
  left: (i * 61 + 7) % 100,
  delay: -((i * 37) % 120) / 10,
  duration: 9 + ((i * 13) % 7),
  size: 0.7 + ((i * 7) % 5) / 10,
  drift: ((i % 2) ? 1 : -1) * (12 + ((i * 11) % 24)),
}));

const GLYPHS = { PETALS: "✿", SNOW: "❄", HEARTS: "♥", LANTERNS: "", CONFETTI: "" };

/** Hạt trang trí rơi / bay; ẩn hoàn toàn khi người dùng bật giảm chuyển động (CSS). */
export function SeasonEffect({ effect }) {
  if (!effect || effect === "NONE" || !(effect in GLYPHS)) return null;
  return (
    <div className={`season-effect season-effect--${effect.toLowerCase()}`} aria-hidden="true">
      {PARTICLES.map((p, i) => (
        <span key={i} className="season-effect__particle"
          style={{
            left: `${p.left}%`, animationDelay: `${p.delay}s`, animationDuration: `${p.duration}s`,
            fontSize: `${p.size}rem`, "--drift": `${p.drift}px`,
          }}>
          {GLYPHS[effect]}
        </span>
      ))}
    </div>
  );
}
