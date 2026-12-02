import { useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import ArticleCard from "../../components/customer/Article/ArticleCard";
import Pagination from "../../components/common/Pagination";
import { storefrontContentApi } from "../../api/storefront/contentApi";
import { ARTICLE_CATEGORIES } from "../../config/articleCategories";
import { usePageMeta } from "../../hooks/usePageMeta";

const PAGE_SIZE = 9;
const TABS = [["", "Tất cả"], ...Object.entries(ARTICLE_CATEGORIES).map(([key, c]) => [key, c.label])];

/** Tạp chí Lunaria: tin tức thời trang và mẹo phối đồ, lọc theo chuyên mục, phân trang bằng nút. */
export default function BlogPage() {
  const [params, setParams] = useSearchParams();
  const category = ARTICLE_CATEGORIES[params.get("category")] ? params.get("category") : "";
  const page = Math.max(1, Number(params.get("page")) || 1);
  const [state, setState] = useState({ key: null, data: null, error: "" });
  const key = `${category}|${page}`;
  usePageMeta(category ? `${ARTICLE_CATEGORIES[category].label} | Lunaria` : "Tạp chí | Lunaria",
    category ? ARTICLE_CATEGORIES[category].description : "Tin tức thời trang và mẹo phối đồ từ Lunaria.");

  useEffect(() => {
    const controller = new AbortController();
    storefrontContentApi.articles({ category, page: page - 1, size: PAGE_SIZE }, { signal: controller.signal })
      .then((data) => setState({ key, data, error: "" }))
      .catch((e) => { if (!controller.signal.aborted) setState({ key, data: null, error: e.message }); });
    return () => controller.abort();
  }, [category, page, key]);

  const select = (next, nextPage = 1) => {
    const query = {};
    if (next) query.category = next;
    if (nextPage > 1) query.page = String(nextPage);
    setParams(query);
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const rows = state.data?.content || [];
  const totalPages = state.data?.page?.totalPages || 1;
  const loading = state.key !== key;

  return (
    <div className="blog-page">
      <header className="blog-page__head">
        <p className="blog-page__eyebrow">Tạp chí Lunaria</p>
        <h1>{category ? ARTICLE_CATEGORIES[category].label : "Tin tức & mẹo phối đồ"}</h1>
        <p>{category ? ARTICLE_CATEGORIES[category].description : "Xu hướng mới nhất và những gợi ý phối đồ dễ áp dụng mỗi ngày."}</p>
      </header>

      <div className="blog-tabs" role="tablist" aria-label="Chuyên mục">
        {TABS.map(([value, label]) => (
          <button key={value || "all"} type="button" role="tab" aria-selected={category === value} onClick={() => select(value)}>
            {label}
          </button>
        ))}
      </div>

      {state.error && <p className="blog-empty" role="alert">{state.error}</p>}
      {!state.error && loading && !state.data && <p className="blog-empty" aria-busy="true">Đang tải bài viết…</p>}
      {!state.error && !loading && rows.length === 0 && <p className="blog-empty">Chưa có bài viết nào trong chuyên mục này.</p>}
      {rows.length > 0 && (
        <div className="blog-grid" aria-busy={loading}>
          {rows.map((article, index) => (
            <ArticleCard key={article.id} article={article} lead={page === 1 && index === 0 && rows.length > 2} />
          ))}
        </div>
      )}
      {totalPages > 1 && (
        <div className="mt-10">
          <Pagination currentPage={page} totalPages={totalPages} onPageChange={(next) => select(category, next)} />
        </div>
      )}
    </div>
  );
}
