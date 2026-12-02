import assert from "node:assert/strict";
import test from "node:test";
import { acceptEvent } from "../src/api/storefront/contentTracker.js";
import { bannerPayload, emptyBannerForm, formatCount, formatCtr, lastDays, themePayload, emptyThemeForm, articlePayload, emptyArticleForm } from "../src/pages/admin/content/contentLogic.js";

const ID = "11111111-2222-3333-4444-555555555555";

test("tracker accepts only known content, real ids and one view per session", () => {
  const seen = new Set();
  assert.deepEqual(acceptEvent("BANNER", ID, "VIEW", seen), { type: "BANNER", id: ID, action: "VIEW" });
  assert.equal(acceptEvent("BANNER", "preview", "VIEW", seen), null);
  assert.equal(acceptEvent("PRODUCT", ID, "VIEW", seen), null);
  assert.equal(acceptEvent("BANNER", ID, "HOVER", seen), null);
  seen.add(`BANNER:${ID}`);
  assert.equal(acceptEvent("BANNER", ID, "VIEW", seen), null);
  // Click luôn được ghi, kể cả đã xem trong phiên.
  assert.deepEqual(acceptEvent("BANNER", ID, "CLICK", seen), { type: "BANNER", id: ID, action: "CLICK" });
});

test("click-through rate and counts are formatted for Vietnamese readers", () => {
  assert.equal(formatCtr(0, 0), "—");
  assert.equal(formatCtr(5, 0), "—");
  assert.equal(formatCtr(1, 1), "100%");
  assert.equal(formatCtr(45, 1000), "4,5%");
  assert.equal(formatCtr(1, 3), "33%");
  assert.equal(formatCount(1234567), "1.234.567");
  assert.equal(formatCount(null), "0");
});

test("lastDays covers today and the days before it", () => {
  assert.deepEqual(lastDays(7, new Date(2026, 11, 2)), { from: "2026-11-26", to: "2026-12-02" });
  assert.deepEqual(lastDays(1, new Date(2026, 0, 1)), { from: "2026-01-01", to: "2026-01-01" });
});

test("forms send the linked campaign or null", () => {
  const banner = { ...emptyBannerForm(new Date(2026, 0, 1)), title: "A" };
  assert.equal(bannerPayload(banner).marketingCampaignId, null);
  assert.equal(bannerPayload({ ...banner, campaignId: ID }).marketingCampaignId, ID);
  assert.equal(themePayload({ ...emptyThemeForm(new Date(2026, 0, 1)), campaignId: ID }).marketingCampaignId, ID);
  assert.equal(articlePayload({ ...emptyArticleForm(new Date(2026, 0, 1)), title: "B" }).marketingCampaignId, null);
});
