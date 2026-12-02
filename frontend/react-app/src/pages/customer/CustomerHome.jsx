import { useEffect, useState } from "react";
import BestSellerSection from "../../components/customer/BestSellerSection";
import BrandsSection from "../../components/customer/BrandsSection";
import CategoryGrid from "../../components/customer/CategoryGrid";
import ExpertSection from "../../components/customer/ExpertSection";
import FlashSaleSection from "../../components/customer/FlashSaleSection";
import HeroSlider from "../../components/customer/HeroSlider";
import LatestArticlesSection from "../../components/customer/LatestArticlesSection";
import PromoBannerStrip from "../../components/customer/PromoBannerStrip";
import ValuesSection from "../../components/customer/ValuesSection";
import VideoSection from "../../components/customer/VideoSection";
import { experts, values } from "../../config/storefrontContent";
import { useHeroSlider } from "../../hooks/useHeroSlider";
import { storefrontApi } from "../../api/storefront/storefrontApi";
import { storefrontContentApi } from "../../api/storefront/contentApi";
import { bannerSlidesFrom, featuredCategories, heroSlidesFrom } from "./homeLogic";

/** Banner CMS đang chạy; không có (hoặc lỗi) thì dựng banner từ bộ sưu tập đang phát hành như trước. */
async function loadHeroSlides(signal) {
  const banners = await storefrontContentApi.banners("HOME_HERO", { signal }).catch(error => {
    if (signal.aborted) throw error;
    return [];
  });
  const fromCms = bannerSlidesFrom(banners);
  if (fromCms.length > 0) return fromCms;
  const page = await storefrontApi.collections("page=0&size=8", { signal });
  return heroSlidesFrom(page?.content);
}

export default function CustomerHome() {
  // null khi đang tải; lỗi API vẫn hiện slide mặc định thay vì để trống banner.
  const [slides, setSlides] = useState(null);
  const [categories, setCategories] = useState([]);
  const { currentIndex, next, prev } = useHeroSlider(slides?.length || 1);

  useEffect(() => {
    const controller = new AbortController();
    loadHeroSlides(controller.signal)
      .then(setSlides)
      .catch(() => { if (!controller.signal.aborted) setSlides(heroSlidesFrom([])); });
    storefrontApi.filters({ signal: controller.signal })
      .then(filters => setCategories(featuredCategories(filters)))
      .catch(() => {});
    return () => controller.abort();
  }, []);

  return (
    <div className="customer-home">
      {slides
        ? <HeroSlider slides={slides} currentIndex={currentIndex} onNext={next} onPrev={prev} />
        : <section className="home-hero" aria-busy="true" aria-label="Đang tải bộ sưu tập nổi bật" />}

      <main className="customer-home__content">
        <FlashSaleSection />
        <PromoBannerStrip placement="HOME_STRIP" />
        <CategoryGrid categories={categories} />
        <BestSellerSection />
        <BrandsSection />
        <VideoSection />
        <LatestArticlesSection />
        <ValuesSection values={values} />
        <ExpertSection experts={experts} />
      </main>
    </div>
  );
}
