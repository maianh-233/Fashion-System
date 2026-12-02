import { useContext, useEffect, useMemo, useState } from "react";
import "./storefrontContent.css";
import "./seasonDecor.css";
import { Link } from "react-router-dom";
import { X } from "lucide-react";
import { storefrontContentApi } from "../../api/storefront/contentApi";
import { resolveSeason, safeHref, seasonCss } from "../../config/seasonalThemes";
import { clearSeasonPreview, readSeasonPreview } from "./seasonPreview";
import { SeasonContext } from "./seasonContext";
import { SeasonBarIcon, SeasonEffect } from "./SeasonDecor";
import { disableContentTracking, trackContent } from "../../api/storefront/contentTracker";


const DISMISS_KEY = "lunaria-season-bar-dismissed";

/**
 * Giao diện theo mùa lễ hội cho trang khách: tải theme đã duyệt đang chạy (hoặc bản xem trước của admin),
 * gán biến màu cho .customer-shell, hiện dải thông báo và hiệu ứng trang trí. Lỗi API thì giữ giao diện mặc định.
 */
export function SeasonalThemeProvider({ children }) {
  const [preview] = useState(() => {
    const draft = readSeasonPreview(window.location.search);
    // Tab xem trước của admin không được tính vào số liệu khách.
    if (draft) disableContentTracking();
    return draft;
  });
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
  useEffect(() => {
    if (!preview && live?.id) trackContent("THEME", live.id);
  }, [preview, live?.id]);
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
        <div className={`season-bar season-bar--${season.preset.toLowerCase()}`}>
          <span className="season-bar__icon" aria-hidden="true"><SeasonBarIcon preset={season.preset} /></span>
          {link
            ? (link.external
              ? <a href={link.href} target="_blank" rel="noopener noreferrer" onClick={() => trackContent("THEME", season.id, "CLICK")}>{season.announcementText}</a>
              : <Link to={link.href} onClick={() => trackContent("THEME", season.id, "CLICK")}>{season.announcementText}</Link>)
            : <span>{season.announcementText}</span>}
          <span className="season-bar__icon" aria-hidden="true"><SeasonBarIcon preset={season.preset} /></span>
          <button type="button" className="season-bar__close" onClick={dismiss} aria-label="Ẩn thông báo">
            <X size={14} aria-hidden="true" />
          </button>
        </div>
      )}
      <SeasonEffect effect={season.effect} />
    </>
  );
}
