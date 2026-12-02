import assert from "node:assert/strict";
import test from "node:test";
import {
  SEASON_PRESETS, contrast, onColor, readableOn, resolveSeason, safeHref, seasonCss, seasonVariables, shade,
} from "../src/config/seasonalThemes.js";
import {
  applyPreset, bannerPayload, bannerToForm, emptyBannerForm, emptyThemeForm, themePayload, themePreviewData, themeToForm,
  validateBannerForm, validateThemeForm,
} from "../src/pages/admin/content/contentLogic.js";
import { bannerSlidesFrom } from "../src/pages/customer/homeLogic.js";
import { clearSeasonPreview, readSeasonPreview, startSeasonPreview } from "../src/components/customer/seasonPreview.js";

function memoryStorage() {
  const data = new Map();
  return {
    getItem: (k) => (data.has(k) ? data.get(k) : null),
    setItem: (k, v) => data.set(k, String(v)),
    removeItem: (k) => data.delete(k),
  };
}

test("safeHref only allows internal paths and https", () => {
  assert.deepEqual(safeHref("/promotions"), { href: "/promotions", external: false });
  assert.deepEqual(safeHref("/"), { href: "/", external: false });
  assert.deepEqual(safeHref("https://lunaria.vn/tet"), { href: "https://lunaria.vn/tet", external: true });
  assert.equal(safeHref("//evil.com"), null);
  assert.equal(safeHref("javascript:alert(1)"), null);
  assert.equal(safeHref("http://insecure.com"), null);
  assert.equal(safeHref(""), null);
});

test("seasonal colours keep text readable on both backgrounds", () => {
  for (const preset of Object.values(SEASON_PRESETS)) {
    const vars = seasonVariables(preset.accent);
    assert.ok(contrast(vars.dark["--shop-accent"], "#121214") >= 4.5, `${preset.label} dark`);
    assert.ok(contrast(vars.light["--shop-accent"], "#fffdf9") >= 4.5, `${preset.label} light`);
    assert.ok(contrast(vars.dark["--season-fill"], vars.dark["--season-on-fill"]) >= 3, `${preset.label} fill`);
  }
  assert.equal(onColor("#f5c518"), "#111111");
  assert.equal(onColor("#2f9e62"), "#111111");
  assert.equal(onColor("#7a1020"), "#ffffff");
  assert.equal(shade("#808080", 1), "#ffffff");
  assert.equal(shade("#808080", -1), "#000000");
  assert.ok(contrast(readableOn("#ffe4f0", "#fffdf9"), "#fffdf9") > contrast("#ffe4f0", "#fffdf9"));
});

test("resolveSeason merges preset defaults with overrides", () => {
  assert.equal(resolveSeason(null), null);
  assert.equal(resolveSeason({ preset: "UNKNOWN" }), null);
  const tet = resolveSeason({ id: "1", preset: "TET", accentColor: null, effect: "SNOW" });
  assert.equal(tet.accent, SEASON_PRESETS.TET.accent);
  assert.equal(tet.effect, "SNOW");
  assert.equal(resolveSeason({ preset: "TET", accentColor: "#ABCDEF", effect: "??" }).accent, "#abcdef");
  assert.equal(resolveSeason({ preset: "TET", effect: "??" }).effect, "PETALS");
  assert.match(seasonCss("#d63a2f"), /\.customer-shell\[data-season\]/);
  assert.match(seasonCss("#d63a2f"), /html\[data-theme="light"\] \.customer-shell\[data-season\]/);
});

test("banner form round trip and validation", () => {
  const empty = emptyBannerForm(new Date(2026, 11, 2, 9, 15), "HOME_STRIP");
  assert.equal(empty.placement, "HOME_STRIP");
  assert.equal(empty.startsAt, "2026-12-02T10:00");
  assert.equal(empty.endsAt, "2026-12-16T10:00");
  assert.equal(validateBannerForm(empty), "Nhập tiêu đề banner");
  const form = { ...empty, title: " Tết ", ctaLabel: "Mua", linkUrl: "" };
  assert.equal(validateBannerForm(form), "Nút bấm cần có đường dẫn");
  assert.match(validateBannerForm({ ...form, linkUrl: "javascript:x" }), /bắt đầu bằng/);
  assert.equal(validateBannerForm({ ...form, linkUrl: "/products", endsAt: form.startsAt }), "Thời gian kết thúc phải sau thời gian bắt đầu");
  assert.equal(validateBannerForm({ ...form, linkUrl: "/products", sortOrder: "1.5" }), "Thứ tự hiển thị là số nguyên từ 0 đến 999");
  const ok = { ...form, linkUrl: "/products", image: { url: "https://x/a.jpg", publicId: "fashion-system/cms/banners/a" } };
  assert.equal(validateBannerForm(ok), "");
  const payload = bannerPayload(ok);
  assert.equal(payload.title, "Tết");
  assert.equal(payload.eyebrow, null);
  assert.equal(payload.imagePublicId, "fashion-system/cms/banners/a");
  assert.equal(payload.mobileImageUrl, null);
  const back = bannerToForm({ ...payload, id: "1", startsAt: "2026-12-02T10:00:00", endsAt: "2026-12-16T10:00:00", sortOrder: 2 });
  assert.equal(back.startsAt, "2026-12-02T10:00");
  assert.deepEqual(back.image, ok.image);
  assert.equal(back.sortOrder, "2");
});

test("CMS banners map to hero slides", () => {
  assert.deepEqual(bannerSlidesFrom(null), []);
  const [slide] = bannerSlidesFrom([{ id: "b1", title: "T", imageUrl: "https://i", mobileImageUrl: null, linkUrl: "/p", ctaLabel: "Go", textTone: "DARK" }]);
  assert.equal(slide.id, "cms-b1");
  assert.equal(slide.image, "https://i");
  assert.equal(slide.cta, "Go");
  assert.equal(slide.tone, "DARK");
});

test("theme form presets, overrides and payload", () => {
  const form = emptyThemeForm(new Date(2026, 0, 1, 8, 0), "TET");
  assert.equal(form.name, "Tết Nguyên Đán");
  assert.equal(validateThemeForm(form), "");
  // Đổi preset: các giá trị còn theo preset cũ được cập nhật.
  const xmas = applyPreset(form, "CHRISTMAS");
  assert.equal(xmas.name, "Giáng sinh");
  assert.equal(xmas.effect, "SNOW");
  assert.equal(xmas.announcementText, SEASON_PRESETS.CHRISTMAS.announcement);
  // Giá trị người dùng đã sửa được giữ lại.
  const custom = applyPreset({ ...form, name: "Tết 2027", effect: "CONFETTI", customAccent: true, accentColor: "#123456" }, "VALENTINE");
  assert.equal(custom.name, "Tết 2027");
  assert.equal(custom.effect, "CONFETTI");
  assert.equal(custom.accentColor, "#123456");
  assert.equal(themePayload(form).accentColor, null);
  assert.equal(themePayload({ ...form, customAccent: true, accentColor: "#ABCDEF" }).accentColor, "#abcdef");
  assert.equal(validateThemeForm({ ...form, customAccent: true, accentColor: "red" }), "Màu nhấn phải có dạng #RRGGBB");
  assert.equal(validateThemeForm({ ...form, announcementText: "", announcementLink: "/x" }), "Đường dẫn cần đi kèm nội dung dải thông báo");
  const api = { id: "t1", name: "N", preset: "TET", accentColor: null, effect: "PETALS", announcementText: null,
    announcementLink: null, decorImageUrl: null, decorImagePublicId: null, startsAt: "2026-01-01T08:00:00", endsAt: "2026-01-10T08:00:00" };
  assert.equal(themeToForm(api).customAccent, false);
  assert.equal(themeToForm(api).accentColor, SEASON_PRESETS.TET.accent);
  assert.equal(themePreviewData(api).id, "t1");
  assert.equal(themePreviewData(form).preset, "TET");
});

test("theme preview hands off to one tab and expires", () => {
  const local = memoryStorage();
  const session = memoryStorage();
  startSeasonPreview({ preset: "TET", name: "Thử" }, local);
  const now = JSON.parse(local.getItem("lunaria-season-preview")).at;
  assert.equal(readSeasonPreview("", { local, session, now }), null);
  assert.equal(readSeasonPreview("?seasonPreview=1", { local, session, now }).name, "Thử");
  // Chuyển trang trong cùng tab: không còn tham số nhưng vẫn giữ bản xem trước.
  assert.equal(readSeasonPreview("", { local, session, now }).name, "Thử");
  clearSeasonPreview(session);
  assert.equal(readSeasonPreview("", { local, session, now }), null);
  const fresh = memoryStorage();
  assert.equal(readSeasonPreview("?seasonPreview=1", { local, session: fresh, now: now + 31 * 60 * 1000 }), null);
});
