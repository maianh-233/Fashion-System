import { useEffect } from "react";
import { ArrowRight, ChevronLeft, ChevronRight } from "lucide-react";
import "./storefrontContent.css";
import { Link } from "react-router-dom";
import Button from "../common/Button";
import { safeHref } from "../../config/seasonalThemes";
import { useSeason } from "./seasonContext";
import { SeasonHeroDecor } from "./SeasonDecor";
import { trackContent } from "../../api/storefront/contentTracker";
import { useInView } from "../../hooks/useInView";

/** Nút / link của slide: link nội bộ dùng router, link https mở tab mới; link không hợp lệ thì không hiện nút. */
function SlideCta({ slide, active }) {
  const target = slide.cta ? safeHref(slide.link) : null;
  if (!target) return null;
  const content = <>{slide.cta} <ArrowRight size={16} aria-hidden="true" /></>;
  const tabIndex = active ? undefined : -1;
  // Slide từ CMS có bannerId: ghi nhận click để báo cáo hiệu quả banner.
  const onClick = slide.bannerId ? () => trackContent("BANNER", slide.bannerId, "CLICK") : undefined;
  return target.external
    ? <a href={target.href} className="home-hero__cta" target="_blank" rel="noopener noreferrer" tabIndex={tabIndex} onClick={onClick}>{content}</a>
    : <Link to={target.href} className="home-hero__cta" tabIndex={tabIndex} onClick={onClick}>{content}</Link>;
}

/**
 * Banner trang chủ; slide không có ảnh dùng nền chữ lớn thay vì ảnh minh họa. Slide có ảnh riêng cho điện thoại thì
 * trình duyệt tự chọn theo độ rộng màn hình. {@code tone: "DARK"} dùng khung chữ sáng cho ảnh nền sáng.
 */
export default function HeroSlider({
  slides,
  currentIndex,
  onNext,
  onPrev,
  decorImageUrl,
}) {
  const season = useSeason();
  const decor = decorImageUrl ?? season?.decorImageUrl;
  const [ref, inView] = useInView(0.5);
  const currentBanner = slides[currentIndex]?.bannerId;
  useEffect(() => {
    if (inView && currentBanner) trackContent("BANNER", currentBanner);
  }, [inView, currentBanner]);
  return (
    <section ref={ref} className="home-hero" aria-roledescription="carousel" aria-label="Bộ sưu tập nổi bật">
      <div
        className="home-hero__track"
        style={{ transform: `translateX(-${currentIndex * 100}%)` }}
      >
        {slides.map((slide, index) => (
          <article
            key={slide.id}
            className={`home-hero__slide${slide.image ? "" : " home-hero__slide--plain"}${slide.tone === "DARK" ? " home-hero__slide--tone-dark" : ""}`}
            aria-hidden={index !== currentIndex}
          >
            {slide.image
              ? (
                <picture>
                  {slide.mobileImage && <source media="(max-width: 640px)" srcSet={slide.mobileImage} />}
                  <img src={slide.image} alt="" className="home-hero__image" loading={index === 0 ? "eager" : "lazy"} />
                </picture>
              )
              : <span className="home-hero__art" aria-hidden="true">{slide.title}</span>}
            <div className="home-hero__overlay" />
            <div className="home-hero__content">
              {slide.eyebrow && <p className="home-hero__eyebrow">{slide.eyebrow}</p>}
              <h1>{slide.title}</h1>
              {slide.description && <p className="home-hero__description">{slide.description}</p>}
              <SlideCta slide={slide} active={index === currentIndex} />
            </div>
          </article>
        ))}
      </div>

      {season
        ? <SeasonHeroDecor preset={season.preset} decorImageUrl={decor} />
        : decor && <img src={decor} alt="" aria-hidden="true" className="home-hero__decor" />}

      {slides.length > 1 && (
        <div className="home-hero__nav">
          <Button type="button" variant="unstyled" onClick={onPrev} aria-label="Slide trước">
            <ChevronLeft size={19} />
          </Button>
          <span>{String(currentIndex + 1).padStart(2, "0")} / {String(slides.length).padStart(2, "0")}</span>
          <Button type="button" variant="unstyled" onClick={onNext} aria-label="Slide tiếp theo">
            <ChevronRight size={19} />
          </Button>
        </div>
      )}
    </section>
  );
}
