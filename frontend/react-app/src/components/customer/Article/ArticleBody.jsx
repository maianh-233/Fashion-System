import ProductCard from "../Product/ProductCard";
import { splitArticleHtml } from "../../../config/articleCategories";
import { useProductCards } from "./useProductCards";
import "./article.css";

/**
 * Nội dung bài viết. HTML đã được backend lọc (ArticleHtml) nên render trực tiếp. HTML được tách tại các khung
 * {@code <div data-product-card="id">}: mỗi đoạn là một khối HTML cố định, thẻ sản phẩm thật là component React xen giữa
 * (không dùng portal vào DOM do innerHTML quản lý, vì React có thể đặt lại innerHTML khi render lại).
 */
export default function ArticleBody({ html }) {
  const parts = splitArticleHtml(html);
  const cards = useProductCards(parts.filter((p) => p.type === "product").map((p) => p.id));
  const byId = new Map(cards.map((card) => [card.id, card]));
  return (
    <div className="article-body">
      {parts.map((part, index) => {
        if (part.type === "html") {
          // HTML đã lọc theo danh sách thẻ cho phép ở backend (ArticleHtml).
          return <div key={`h${index}`} className="article-body__part" dangerouslySetInnerHTML={{ __html: part.html }} />;
        }
        const card = byId.get(part.id);
        return card ? <div key={`p${index}`} className="article-product-embed"><ProductCard product={card} /></div> : null;
      })}
    </div>
  );
}
