import { useEffect, useState } from "react";
import { trackContent } from "../../api/storefront/contentTracker";
import { useInView } from "../../hooks/useInView";
import "./storefrontContent.css";
import { Link } from "react-router-dom";
import { storefrontContentApi } from "../../api/storefront/contentApi";
import { safeHref } from "../../config/seasonalThemes";

/** Một banner dạng thẻ ảnh; bấm cả thẻ để mở link (nội bộ qua router, https mở tab mới). */
export function PromoBannerCard({ banner, track = false }) {
  const target = safeHref(banner.linkUrl);
  const [ref, inView] = useInView(0.5);
  useEffect(() => {
    if (track && inView) trackContent("BANNER", banner.id);
  }, [track, inView, banner.id]);
  const onClick = track ? () => trackContent("BANNER", banner.id, "CLICK") : undefined;
  const body = (
    <>
      <picture>
        {banner.mobileImageUrl && <source media="(max-width: 640px)" srcSet={banner.mobileImageUrl} />}
        <img src={banner.imageUrl} alt="" loading="lazy" />
      </picture>
      <span className={`promo-strip__text${banner.textTone === "DARK" ? " promo-strip__text--dark" : ""}`}>
        {banner.eyebrow && <small>{banner.eyebrow}</small>}
        <strong>{banner.title}</strong>
        {banner.description && <span>{banner.description}</span>}
        {banner.ctaLabel && target && <em>{banner.ctaLabel} →</em>}
      </span>
    </>
  );
  if (!target) return <div ref={ref} className="promo-strip__card">{body}</div>;
  return target.external
    ? <a ref={ref} className="promo-strip__card" href={target.href} target="_blank" rel="noopener noreferrer" onClick={onClick}>{body}</a>
    : <Link ref={ref} className="promo-strip__card" to={target.href} onClick={onClick}>{body}</Link>;
}

/** Dải banner quảng bá của một vị trí CMS; không có banner đang chạy thì không chiếm chỗ. */
export default function PromoBannerStrip({ placement }) {
  const [banners, setBanners] = useState([]);

  useEffect(() => {
    const controller = new AbortController();
    storefrontContentApi.banners(placement, { signal: controller.signal })
      .then((rows) => setBanners((rows || []).filter((b) => b.imageUrl)))
      .catch(() => {});
    return () => controller.abort();
  }, [placement]);

  if (!banners.length) return null;
  return (
    <section className={`promo-strip promo-strip--${Math.min(banners.length, 3)}`} aria-label="Chương trình nổi bật">
      {banners.map((banner) => <PromoBannerCard key={banner.id} banner={banner} track />)}
    </section>
  );
}
