package com.fashionsystem.fashion_system.promotion;

/** Loại khuyến mãi; quyết định các trường cấu hình được phép sử dụng. */
public enum PromotionType {
    /** Giảm trên giá trị đơn hàng. */
    ORDER,
    /** Giảm cho các sản phẩm được chọn. */
    PRODUCT,
    /** Khách hàng dùng điểm tích lũy để đổi lấy khuyến mãi. */
    POINT_REDEMPTION,
    /** Mẫu voucher sinh nhật: hệ thống phát cho từng khách vào đầu tháng sinh, dùng trong tháng đó. */
    BIRTHDAY,
    /** Mẫu voucher của chiến dịch theo nhóm khách: hệ thống phát voucher riêng có hạn cho từng khách trong nhóm. */
    CAMPAIGN
}
