import { Link } from "react-router-dom";
import { ARTICLE_CATEGORIES, formatArticleDate } from "../../../config/articleCategories";
import "./article.css";

/** Thẻ bài viết trong danh sách / trang chủ; {@code lead} = thẻ lớn đầu trang. */
export default function ArticleCard({ article, lead = false, headingLevel = "h3" }) {
  const Heading = headingLevel;
  return (
    <Link to={`/blog/${article.slug}`} className={`article-card${lead ? " article-card--lead" : ""}`}>
      <div className="article-card__media">
        {article.coverImageUrl && <img src={article.coverImageUrl} alt="" loading={lead ? "eager" : "lazy"} />}
        <span className="article-card__badge">{ARTICLE_CATEGORIES[article.category]?.short || article.category}</span>
      </div>
      <div className="article-card__meta">
        <span>{formatArticleDate(article.publishedAt)}</span>
        <span>{article.readingMinutes} phút đọc</span>
      </div>
      <Heading>{article.title}</Heading>
      {article.excerpt && <p>{article.excerpt}</p>}
    </Link>
  );
}
