import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { ArrowLeft } from "lucide-react";
import ArticleBody from "../../components/customer/Article/ArticleBody";
import ArticleCard from "../../components/customer/Article/ArticleCard";
import ProductCard from "../../components/customer/Product/ProductCard";
import { useProductCards } from "../../components/customer/Article/useProductCards";
import { storefrontContentApi } from "../../api/storefront/contentApi";
import { ARTICLE_CATEGORIES, formatArticleDate } from "../../config/articleCategories";
import { usePageMeta } from "../../hooks/usePageMeta";
import { trackContent } from "../../api/storefront/contentTracker";

/** Chi tiết bài viết: nội dung, "Mua theo bài viết" (sản phẩm gợi ý) và bài liên quan cùng chuyên mục. */
export default function ArticlePage() {
  const { slug } = useParams();
  const [state, setState] = useState({ slug: null, article: null, error: "" });

  useEffect(() => {
    const controller = new AbortController();
    storefrontContentApi.article(slug, { signal: controller.signal })
      .then((article) => setState({ slug, article, error: "" }))
      .catch((e) => {
        if (controller.signal.aborted) return;
        setState({ slug, article: null, error: e.status === 404 ? "Bài viết không tồn tại hoặc đã được ẩn." : e.message });
      });
    window.scrollTo({ top: 0 });
    return () => controller.abort();
  }, [slug]);

  const article = state.slug === slug ? state.article : null;
  const products = useProductCards(article?.productIds || []);
  usePageMeta(article ? `${article.seoTitle || article.title} | Lunaria` : null, article?.seoDescription || article?.excerpt);
  useEffect(() => {
    if (article?.id) trackContent("ARTICLE", article.id);
  }, [article?.id]);
  const trackProductClick = (event) => {
    if (article?.id && event.target.closest?.('a[href*="/productdetail"]')) trackContent("ARTICLE", article.id, "CLICK");
  };

  if (state.slug === slug && state.error) {
    return (
      <div className="blog-page">
        <p className="blog-empty" role="alert">{state.error}</p>
        <p className="text-center"><Link to="/blog" className="article-back"><ArrowLeft size={15} />Về Tạp chí</Link></p>
      </div>
    );
  }
  if (!article) return <div className="blog-page"><p className="blog-empty" aria-busy="true">Đang tải bài viết…</p></div>;

  const category = ARTICLE_CATEGORIES[article.category];
  return (
    <article className="article-page" onClickCapture={trackProductClick}>
      <header className="article-hero">
        <p className="article-eyebrow">
          <Link to={`/blog?category=${article.category}`}>{category?.label || article.category}</Link>
        </p>
        <h1>{article.title}</h1>
        {article.excerpt && <p className="article-hero__excerpt">{article.excerpt}</p>}
        <div className="article-hero__meta">
          {article.authorName && <span>{article.authorName}</span>}
          <span>{formatArticleDate(article.publishedAt)}</span>
          <span>{article.readingMinutes} phút đọc</span>
        </div>
      </header>
      {article.coverImageUrl && (
        <div className="article-cover"><img src={article.coverImageUrl} alt="" /></div>
      )}
      <div className="article-content">
        <ArticleBody html={article.bodyHtml} />
        <p className="mt-10"><Link to="/blog" className="article-back"><ArrowLeft size={15} />Về Tạp chí</Link></p>
      </div>

      {products.length > 0 && (
        <section className="article-section" aria-labelledby="article-shop">
          <h2 id="article-shop">Mua theo bài viết</h2>
          <div className="article-products">
            {products.map((product) => <ProductCard key={product.id} product={product} />)}
          </div>
        </section>
      )}

      {article.related?.length > 0 && (
        <section className="article-section" aria-labelledby="article-related">
          <h2 id="article-related">Có thể bạn thích</h2>
          <div className="blog-grid">
            {article.related.map((item) => <ArticleCard key={item.id} article={item} />)}
          </div>
        </section>
      )}
    </article>
  );
}
