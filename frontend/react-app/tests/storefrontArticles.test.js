import assert from "node:assert/strict";
import test from "node:test";
import { embeddedProductIds, isSlug, slugify, splitArticleHtml } from "../src/config/articleCategories.js";
import {
  articlePayload, articleToForm, emptyArticleForm, htmlText, validateArticleForm, withTitle,
} from "../src/pages/admin/content/contentLogic.js";

const P1 = "11111111-2222-3333-4444-555555555555";
const P2 = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee";

test("slugify matches the backend for Vietnamese titles", () => {
  assert.equal(slugify("Mẹo phối đồ mùa Đông 2027!"), "meo-phoi-do-mua-dong-2027");
  assert.equal(slugify("  Áo dài — Tết  "), "ao-dai-tet");
  assert.equal(slugify("!!!"), "");
  assert.equal(slugify("a".repeat(200)).length, 120);
  assert.ok(isSlug("ao-dai-tet"));
  assert.ok(!isSlug("Ao-Dai"));
  assert.ok(!isSlug("ao--dai"));
});

test("article HTML splits at top-level product embeds", () => {
  const html = `<p>A</p><div data-product-card="${P1}"></div><ul><li>B</li></ul><div data-product-card="${P2}"></div>`;
  assert.deepEqual(splitArticleHtml(html), [
    { type: "html", html: "<p>A</p>" },
    { type: "product", id: P1 },
    { type: "html", html: "<ul><li>B</li></ul>" },
    { type: "product", id: P2 },
  ]);
  assert.deepEqual(splitArticleHtml(""), []);
  assert.deepEqual(splitArticleHtml("<p>x</p>"), [{ type: "html", html: "<p>x</p>" }]);
  assert.deepEqual(embeddedProductIds(html + html), [P1, P2]);
});

test("article form: title drives slug until the slug is edited", () => {
  const form = emptyArticleForm(new Date(2026, 11, 2, 9, 30, 45));
  assert.equal(form.startsAt, "2026-12-02T09:30");
  assert.equal(form.category, "STYLING_TIPS");
  const titled = withTitle(form, "Phối đồ ngày Tết");
  assert.equal(titled.slug, "phoi-do-ngay-tet");
  const touched = withTitle({ ...titled, slug: "tet", slugTouched: true }, "Tiêu đề khác");
  assert.equal(touched.slug, "tet");
});

test("article form validation and payload", () => {
  const form = { ...withTitle(emptyArticleForm(new Date(2026, 0, 1, 8, 0)), "Bài viết"), bodyHtml: "<p>Nội dung</p>" };
  assert.equal(validateArticleForm({ ...form, title: " " }), "Nhập tiêu đề bài viết");
  assert.match(validateArticleForm({ ...form, slug: "Có Dấu" }), /chữ thường không dấu/);
  assert.equal(validateArticleForm({ ...form, endsAt: form.startsAt }), "Thời gian ẩn bài phải sau thời gian đăng");
  assert.equal(validateArticleForm({ ...form, products: Array.from({ length: 13 }, (_, i) => ({ id: String(i) })) }), "Tối đa 12 sản phẩm gợi ý");
  assert.equal(validateArticleForm(form), "");
  const payload = articlePayload({ ...form, products: [{ id: P1, name: "Áo" }], cover: { url: "https://x/c.jpg", publicId: "fashion-system/cms/articles/c" } });
  assert.equal(payload.slug, "bai-viet");
  assert.equal(payload.endsAt, null);
  assert.deepEqual(payload.productIds, [P1]);
  assert.equal(payload.coverImagePublicId, "fashion-system/cms/articles/c");
  assert.equal(payload.excerpt, null);
  const back = articleToForm({ ...payload, id: "a1", startsAt: "2026-01-01T08:00:00", endsAt: null, products: [{ id: P1, name: "Áo", imageUrl: null }] });
  assert.equal(back.slugTouched, true);
  assert.equal(back.endsAt, "");
  assert.deepEqual(back.products, [{ id: P1, name: "Áo", imageUrl: null }]);
  assert.equal(htmlText("<h2>Xin</h2><p>chào&nbsp;bạn</p>"), "Xin chào bạn");
});
