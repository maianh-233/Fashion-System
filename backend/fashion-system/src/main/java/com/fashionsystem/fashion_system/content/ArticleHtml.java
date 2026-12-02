package com.fashionsystem.fashion_system.content;

import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.safety.Safelist;

/**
 * HTML bài viết từ trình soạn TipTap → HTML an toàn để trang khách render trực tiếp. Chỉ giữ các thẻ trình soạn tạo ra;
 * bỏ mọi thuộc tính / thẻ khác (script, style, on*, iframe…). Link chỉ nhận đường dẫn nội bộ (/...) hoặc https;
 * ảnh chỉ https; thẻ sản phẩm nhúng là {@code <div data-product-card="uuid">}.
 */
final class ArticleHtml {
    static final int MAX_LENGTH = 200_000;
    private static final Pattern UUID_TEXT = Pattern.compile("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$");
    private static final Pattern INTERNAL = Pattern.compile("^/(?!/)\\S*$");
    private static final Pattern HTTPS = Pattern.compile("^https://\\S+$");
    private static final int WORDS_PER_MINUTE = 200;

    private static final Safelist SAFELIST = new Safelist()
            .addTags("p", "br", "h2", "h3", "h4", "strong", "b", "em", "i", "u", "s", "a", "ul", "ol", "li",
                    "blockquote", "hr", "img", "code", "pre", "div")
            .addAttributes("a", "href", "target")
            .addAttributes("img", "src", "alt")
            .addAttributes("div", "data-product-card");

    private ArticleHtml() {
    }

    /** Kết quả lọc: HTML an toàn, id sản phẩm nhúng theo thứ tự xuất hiện, số phút đọc ước tính. */
    record Clean(String html, Set<UUID> embeddedProducts, int readingMinutes) {
    }

    static Clean clean(String raw) {
        String input = raw == null ? "" : raw;
        if (input.length() > MAX_LENGTH) throw new IllegalArgumentException("Nội dung bài viết quá dài");
        // Safelist bỏ thuộc tính không cho phép; kiểm tra giá trị href / src / data-* ở bước sau trên cây DOM.
        Document doc = Jsoup.parseBodyFragment(Jsoup.clean(input, "", SAFELIST, new Document.OutputSettings().prettyPrint(false)));
        doc.outputSettings().prettyPrint(false);

        for (Element a : doc.select("a")) {
            String href = a.attr("href").trim();
            if (INTERNAL.matcher(href).matches()) {
                a.removeAttr("target");
                a.attr("href", href);
            } else if (HTTPS.matcher(href).matches()) {
                a.attr("href", href).attr("target", "_blank").attr("rel", "noopener noreferrer nofollow");
            } else {
                a.unwrap();
            }
        }
        for (Element img : doc.select("img")) {
            String src = img.attr("src").trim();
            if (!HTTPS.matcher(src).matches()) img.remove();
            else img.attr("src", src).attr("loading", "lazy");
        }
        Set<UUID> products = new LinkedHashSet<>();
        for (Element div : doc.select("div")) {
            String id = div.attr("data-product-card").trim();
            if (UUID_TEXT.matcher(id).matches()) {
                UUID productId = UUID.fromString(id);
                products.add(productId);
                // Khung giữ chỗ rỗng; trang khách tự gắn thẻ sản phẩm vào.
                div.empty().clearAttributes().attr("data-product-card", productId.toString());
                // Trang khách tách HTML tại các khung này nên chúng phải ở cấp cao nhất: khung lọt trong danh sách /
                // trích dẫn (vd. khi dán) được dời ra ngay sau khối cấp cao nhất chứa nó.
                Element top = div;
                while (top.parent() != null && top.parent() != doc.body()) top = top.parent();
                if (top != div) {
                    div.remove();
                    top.after(div);
                }
            } else {
                div.unwrap();
            }
        }
        String text = doc.body().text();
        int words = text.isBlank() ? 0 : text.trim().split("\\s+").length;
        return new Clean(doc.body().html(), products, Math.max(1, (int) Math.ceil(words / (double) WORDS_PER_MINUTE)));
    }

    /** Văn bản thuần của bài (để kiểm tra bài có nội dung hay không). */
    static String plainText(String html) {
        return html == null ? "" : Jsoup.parseBodyFragment(html).text().trim();
    }

    /** "Mẹo phối đồ mùa Đông 2027!" → "meo-phoi-do-mua-dong-2027". */
    static String slugify(String text) {
        String base = Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd').replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (base.length() > 120) base = base.substring(0, 120).replaceAll("-+$", "");
        return base;
    }
}
