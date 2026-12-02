-- Quản lý nội dung trang khách (CMS) — Phase 3: gắn nội dung vào chiến dịch marketing và đếm lượt xem / click.
-- Liên kết là khóa ngoại từ bảng CMS sang marketing_campaigns (không ALTER bảng của module Marketing); xóa chiến dịch
-- chỉ gỡ liên kết.

ALTER TABLE cms_banners  ADD COLUMN marketing_campaign_id UUID REFERENCES marketing_campaigns(id) ON DELETE SET NULL;
ALTER TABLE cms_themes   ADD COLUMN marketing_campaign_id UUID REFERENCES marketing_campaigns(id) ON DELETE SET NULL;
ALTER TABLE cms_articles ADD COLUMN marketing_campaign_id UUID REFERENCES marketing_campaigns(id) ON DELETE SET NULL;
CREATE INDEX idx_cms_banners_campaign  ON cms_banners (marketing_campaign_id)  WHERE marketing_campaign_id IS NOT NULL;
CREATE INDEX idx_cms_themes_campaign   ON cms_themes (marketing_campaign_id)   WHERE marketing_campaign_id IS NOT NULL;
CREATE INDEX idx_cms_articles_campaign ON cms_articles (marketing_campaign_id) WHERE marketing_campaign_id IS NOT NULL;

-- Số liệu gộp theo ngày (giờ Việt Nam) cho từng nội dung. Ý nghĩa:
--   BANNER : views = lần banner hiện trong khung nhìn, clicks = lần bấm banner
--   ARTICLE: views = lần mở bài,                        clicks = lần bấm sang sản phẩm từ bài
--   THEME  : views = phiên xem trang khi theme đang chạy, clicks = lần bấm dải thông báo
-- Trình duyệt chỉ gửi mỗi sự kiện xem một lần mỗi phiên nên đây là số ước lượng, không phải số khách duy nhất.
-- Không có khóa ngoại vì content_id trỏ tới 3 bảng; xóa nội dung thì xóa luôn số liệu (trong service).
CREATE TABLE cms_content_stats (
    content_type VARCHAR(10) NOT NULL CHECK (content_type IN ('BANNER', 'THEME', 'ARTICLE')),
    content_id   UUID NOT NULL,
    day          DATE NOT NULL,
    views        INTEGER NOT NULL DEFAULT 0 CHECK (views >= 0),
    clicks       INTEGER NOT NULL DEFAULT 0 CHECK (clicks >= 0),
    PRIMARY KEY (content_type, content_id, day)
);
CREATE INDEX idx_cms_content_stats_day ON cms_content_stats (day);
