-- Quản lý nội dung trang khách hàng (CMS) — Phase 1: banner và giao diện theo mùa lễ hội.
-- Marketing soạn nháp và gửi duyệt; Admin duyệt thì nội dung tự hiện trên trang khách trong khung starts_at → ends_at.
-- Trạng thái lưu: DRAFT → PENDING_APPROVAL → APPROVED / REJECTED. Gỡ nội dung đã duyệt đưa về DRAFT.
-- Giai đoạn Sắp chạy / Đang chạy / Đã kết thúc tính từ thời gian, không lưu.
-- Tiền tố cms_ để không nhầm với marketing_campaigns / voucher_campaigns.

CREATE TABLE cms_banners (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    placement              VARCHAR(30) NOT NULL CHECK (placement IN ('HOME_HERO', 'HOME_STRIP', 'PROMOTION_PAGE')),
    eyebrow                VARCHAR(80),
    title                  VARCHAR(150) NOT NULL,
    description            VARCHAR(500),
    cta_label              VARCHAR(40),
    link_url               VARCHAR(500),
    image_url              VARCHAR(1000),
    image_public_id        VARCHAR(500),
    mobile_image_url       VARCHAR(1000),
    mobile_image_public_id VARCHAR(500),
    text_tone              VARCHAR(10) NOT NULL DEFAULT 'LIGHT' CHECK (text_tone IN ('LIGHT', 'DARK')),
    sort_order             INTEGER NOT NULL DEFAULT 0,
    starts_at              TIMESTAMP NOT NULL,
    ends_at                TIMESTAMP NOT NULL,
    status                 VARCHAR(20) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'REJECTED')),
    submitted_by           UUID REFERENCES users(id) ON DELETE SET NULL,
    submitted_at           TIMESTAMP,
    decided_by             UUID REFERENCES users(id) ON DELETE SET NULL,
    decided_at             TIMESTAMP,
    decision_note          VARCHAR(500),
    created_by             UUID REFERENCES users(id) ON DELETE SET NULL,
    created_at             TIMESTAMP NOT NULL DEFAULT (now() AT TIME ZONE 'UTC'),
    updated_by             UUID REFERENCES users(id) ON DELETE SET NULL,
    updated_at             TIMESTAMP,
    CONSTRAINT chk_cms_banners_window CHECK (ends_at > starts_at),
    -- Link nội bộ (/...) hoặc https; chặn javascript: và các scheme khác.
    CONSTRAINT chk_cms_banners_link CHECK (link_url IS NULL OR link_url ~ '^(/[^/]|/$|https://)')
);
CREATE INDEX idx_cms_banners_live ON cms_banners (placement, status, starts_at, ends_at);
CREATE INDEX idx_cms_banners_created ON cms_banners (created_at DESC);

-- Giao diện theo mùa: một preset (bảng màu + hiệu ứng mặc định) cộng phần tùy chỉnh. Mỗi thời điểm tối đa một theme
-- đã duyệt đang chạy — kiểm tra khi duyệt (khóa advisory trong service), không dùng exclusion constraint.
CREATE TABLE cms_themes (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                  VARCHAR(120) NOT NULL,
    preset                VARCHAR(20) NOT NULL
        CHECK (preset IN ('TET', 'VALENTINE', 'MID_AUTUMN', 'CHRISTMAS', 'BLACK_FRIDAY')),
    accent_color          VARCHAR(7) CHECK (accent_color IS NULL OR accent_color ~ '^#[0-9a-fA-F]{6}$'),
    effect                VARCHAR(20) NOT NULL DEFAULT 'NONE'
        CHECK (effect IN ('NONE', 'PETALS', 'SNOW', 'HEARTS', 'LANTERNS', 'CONFETTI')),
    announcement_text     VARCHAR(200),
    announcement_link     VARCHAR(500),
    decor_image_url       VARCHAR(1000),
    decor_image_public_id VARCHAR(500),
    starts_at             TIMESTAMP NOT NULL,
    ends_at               TIMESTAMP NOT NULL,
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
    CONSTRAINT chk_cms_themes_window CHECK (ends_at > starts_at),
    CONSTRAINT chk_cms_themes_link CHECK (announcement_link IS NULL OR announcement_link ~ '^(/[^/]|/$|https://)')
);
CREATE INDEX idx_cms_themes_live ON cms_themes (status, starts_at, ends_at);
CREATE INDEX idx_cms_themes_created ON cms_themes (created_at DESC);

-- ========== QUYỀN (nhóm thuộc module MARKETING có sẵn) ==========

INSERT INTO permission_groups(id, name, code, description, created_at, module_id)
SELECT (substr(md5('permission_group:STOREFRONT_CONTENT'),1,8) || '-' || substr(md5('permission_group:STOREFRONT_CONTENT'),9,4) || '-' ||
        substr(md5('permission_group:STOREFRONT_CONTENT'),13,4) || '-' || substr(md5('permission_group:STOREFRONT_CONTENT'),17,4) || '-' ||
        substr(md5('permission_group:STOREFRONT_CONTENT'),21,12))::uuid,
       'Nội dung trang khách', 'STOREFRONT_CONTENT', 'Banner, giao diện mùa lễ hội và bài viết trên trang khách hàng',
       current_timestamp, m.id
FROM modules m WHERE m.code = 'MARKETING'
ON CONFLICT (code) DO NOTHING;

INSERT INTO permissions(id, code, name, group_id, description, created_at)
SELECT (substr(md5('permission:' || p.code),1,8) || '-' || substr(md5('permission:' || p.code),9,4) || '-' ||
        substr(md5('permission:' || p.code),13,4) || '-' || substr(md5('permission:' || p.code),17,4) || '-' ||
        substr(md5('permission:' || p.code),21,12))::uuid,
       p.code, p.name, g.id, p.description, current_timestamp
FROM permission_groups g
CROSS JOIN (VALUES
    ('CONTENT_VIEW', 'Xem nội dung trang khách', 'Xem banner và giao diện mùa lễ hội ở mọi trạng thái'),
    ('CONTENT_MANAGE', 'Soạn nội dung trang khách', 'Tạo, sửa, gửi duyệt, gỡ banner và giao diện mùa lễ hội'),
    ('CONTENT_PUBLISH', 'Duyệt nội dung trang khách', 'Duyệt hoặc từ chối để nội dung hiện lên trang khách hàng')
) AS p(code, name, description)
WHERE g.code = 'STOREFRONT_CONTENT'
ON CONFLICT (code) DO NOTHING;

INSERT INTO role_permissions(role_id, permission_id, scope)
SELECT r.id, p.id, 'ALL' FROM roles r CROSS JOIN permissions p
WHERE (r.code IN ('SUPER_ADMIN', 'ADMIN') AND p.code IN ('CONTENT_VIEW', 'CONTENT_MANAGE', 'CONTENT_PUBLISH'))
   OR (r.code = 'MARKETING' AND p.code IN ('CONTENT_VIEW', 'CONTENT_MANAGE'))
ON CONFLICT (role_id, permission_id) DO NOTHING;
