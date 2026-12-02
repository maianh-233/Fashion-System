-- Quản lý nội dung trang khách (CMS) — Phase 2: bài viết "Tin tức thời trang" và "Mẹo phối đồ".
-- Cùng quy trình duyệt với banner / giao diện (V28): DRAFT → PENDING_APPROVAL → APPROVED / REJECTED.
-- starts_at = thời điểm đăng (hẹn giờ được); ends_at tùy chọn để tự ẩn bài theo chiến dịch.
-- body_html đã được backend lọc theo danh sách thẻ cho phép (jsoup) trước khi lưu — không lưu HTML thô.

CREATE TABLE cms_articles (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category              VARCHAR(20) NOT NULL CHECK (category IN ('NEWS', 'STYLING_TIPS')),
    title                 VARCHAR(200) NOT NULL,
    slug                  VARCHAR(160) NOT NULL UNIQUE CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    excerpt               VARCHAR(300),
    author_name           VARCHAR(100),
    cover_image_url       VARCHAR(1000),
    cover_image_public_id VARCHAR(500),
    body_html             TEXT NOT NULL DEFAULT '',
    reading_minutes       INTEGER NOT NULL DEFAULT 1 CHECK (reading_minutes >= 1),
    seo_title             VARCHAR(160),
    seo_description       VARCHAR(300),
    featured              BOOLEAN NOT NULL DEFAULT false,
    starts_at             TIMESTAMP NOT NULL,
    ends_at               TIMESTAMP,
    status                VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED')),
    submitted_by          UUID REFERENCES users(id) ON DELETE SET NULL,
    submitted_at          TIMESTAMP,
    decided_by            UUID REFERENCES users(id) ON DELETE SET NULL,
    decided_at            TIMESTAMP,
    decision_note         VARCHAR(500),
    created_by            UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at            TIMESTAMP NOT NULL DEFAULT (now() AT TIME ZONE 'UTC'),
    updated_by            UUID REFERENCES users(id) ON DELETE SET NULL,
    updated_at            TIMESTAMP,
    CONSTRAINT chk_cms_articles_window CHECK (ends_at IS NULL OR ends_at > starts_at)
);
CREATE INDEX idx_cms_articles_live ON cms_articles (status, category, starts_at DESC);
CREATE INDEX idx_cms_articles_created ON cms_articles (created_at DESC);

-- Sản phẩm gợi ý cuối bài ("Mua theo bài viết"), theo thứ tự; sản phẩm bị xóa thì tự gỡ khỏi bài.
CREATE TABLE cms_article_products (
    article_id  UUID NOT NULL REFERENCES cms_articles(id) ON DELETE CASCADE,
    product_id  UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    sort_order  INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (article_id, product_id)
);
CREATE INDEX idx_cms_article_products_product ON cms_article_products (product_id);
