package com.fashionsystem.fashion_system.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class ArticleHtmlTest {

    @Test
    void removesScriptsHandlersAndUnsafeLinks() {
        String html = ArticleHtml.clean("""
                <p onclick="steal()">Xin <strong>chào</strong><script>alert(1)</script></p>
                <a href="javascript:alert(1)">xấu</a> <a href="//evil.com/x">giao thức tương đối</a>
                <iframe src="https://evil.com"></iframe><style>p{}</style>
                <img src="http://insecure.com/a.jpg"><img src="javascript:x"><img src="data:image/png;base64,AA">
                """).html();
        assertThat(html).doesNotContain("script", "onclick", "javascript", "iframe", "style", "evil.com", "insecure", "data:");
        assertThat(html).contains("<strong>chào</strong>", "xấu", "giao thức tương đối");
    }

    @Test
    void keepsEditorFormattingAndHardensExternalLinks() {
        String html = ArticleHtml.clean("""
                <h2>Mẹo</h2><ul><li>Áo</li></ul><blockquote>Trích</blockquote>
                <a href="/products?category=ao" target="_blank">nội bộ</a>
                <a href="https://lunaria.vn/blog">ngoài</a>
                <img src="https://res.cloudinary.com/x/fashion-system/cms/articles/a.jpg" alt="Áo">
                """).html();
        assertThat(html).contains("<h2>Mẹo</h2>", "<li>Áo</li>", "<blockquote>Trích</blockquote>");
        assertThat(html).contains("<a href=\"/products?category=ao\">nội bộ</a>");
        assertThat(html).contains("href=\"https://lunaria.vn/blog\" target=\"_blank\" rel=\"noopener noreferrer nofollow\"");
        assertThat(html).contains("alt=\"Áo\"", "loading=\"lazy\"");
    }

    @Test
    void keepsOnlyValidProductEmbeds() {
        UUID product = UUID.randomUUID();
        ArticleHtml.Clean clean = ArticleHtml.clean("<div data-product-card=\"" + product + "\" class=\"x\"><b>cũ</b></div>"
                + "<div data-product-card=\"1 or 1=1\">giữ chữ</div><div style=\"color:red\">thường</div>");
        assertThat(clean.embeddedProducts()).containsExactly(product);
        assertThat(clean.html()).contains("<div data-product-card=\"" + product + "\"></div>");
        assertThat(clean.html()).doesNotContain("1 or 1=1", "class=", "style=", "cũ");
        assertThat(clean.html()).contains("giữ chữ", "thường");
    }

    @Test
    void movesNestedProductEmbedsToTopLevel() {
        UUID product = UUID.randomUUID();
        String html = ArticleHtml.clean("<ul><li><p>Áo</p><div data-product-card=\"" + product + "\"></div></li></ul><p>Sau</p>").html();
        assertThat(html).isEqualTo("<ul><li><p>Áo</p></li></ul><div data-product-card=\"" + product + "\"></div><p>Sau</p>");
    }

    @Test
    void estimatesReadingTimeAndRejectsHugeBodies() {
        assertThat(ArticleHtml.clean("").readingMinutes()).isEqualTo(1);
        assertThat(ArticleHtml.clean("<p>" + "từ ".repeat(450) + "</p>").readingMinutes()).isEqualTo(3);
        assertThatThrownBy(() -> ArticleHtml.clean("a".repeat(ArticleHtml.MAX_LENGTH + 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void slugifiesVietnameseTitles() {
        assertThat(ArticleHtml.slugify("Mẹo phối đồ mùa Đông 2027!")).isEqualTo("meo-phoi-do-mua-dong-2027");
        assertThat(ArticleHtml.slugify("  Áo dài — Tết  ")).isEqualTo("ao-dai-tet");
        assertThat(ArticleHtml.slugify("!!!")).isEmpty();
        assertThat(ArticleHtml.slugify("a".repeat(200))).hasSize(120);
    }

    @Test
    void excerptFallsBackToBodyText() {
        assertThat(ContentArticleService.excerptOf("Tóm tắt", "<p>bỏ qua</p>")).isEqualTo("Tóm tắt");
        assertThat(ContentArticleService.excerptOf(null, "<p>Ngắn gọn</p>")).isEqualTo("Ngắn gọn");
        assertThat(ContentArticleService.excerptOf(null, "<p>" + "chữ ".repeat(100) + "</p>")).endsWith("…").hasSizeLessThan(185);
    }
}
