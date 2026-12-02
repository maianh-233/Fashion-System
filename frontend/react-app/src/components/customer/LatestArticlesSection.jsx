import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import ArticleCard from "./Article/ArticleCard";
import { storefrontContentApi } from "../../api/storefront/contentApi";

/** Mục trang chủ: 3 bài mới nhất của tạp chí (ưu tiên mẹo phối đồ); không có bài thì không hiện mục. */
export default function LatestArticlesSection() {
  const [articles, setArticles] = useState([]);

  useEffect(() => {
    const controller = new AbortController();
    const { signal } = controller;
    storefrontContentApi.articles({ category: "STYLING_TIPS", size: 3 }, { signal })
      .then(async (tips) => {
        const rows = tips?.content || [];
        if (rows.length >= 3) return rows;
        const all = await storefrontContentApi.articles({ size: 3 }, { signal });
        return all?.content || [];
      })
      .then(setArticles)
      .catch(() => {});
    return () => controller.abort();
  }, []);

  if (articles.length === 0) return null;
  return (
    <section className="home-section home-articles" aria-labelledby="home-articles-title">
      <div className="home-section__heading">
        <div>
          <p>Tạp chí Lunaria</p>
          <h2 id="home-articles-title">Mẹo phối đồ &amp; xu hướng</h2>
        </div>
        <Link to="/blog" className="home-section__link">Xem tất cả bài viết</Link>
      </div>
      <div className="blog-grid">
        {articles.map((article) => <ArticleCard key={article.id} article={article} />)}
      </div>
    </section>
  );
}
