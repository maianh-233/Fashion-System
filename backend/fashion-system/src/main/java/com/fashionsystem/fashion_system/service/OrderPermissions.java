package com.fashionsystem.fashion_system.service;

import com.fashionsystem.fashion_system.security.Permissions;

/** Mã quyền của module đơn hàng (bảng permissions, nhóm ORDER). */
public final class OrderPermissions {
    public static final String VIEW = Permissions.ORDER_VIEW;
    /** Tạo đơn bán tại quầy (offline). */
    public static final String CREATE_OFFLINE = Permissions.ORDER_CREATE;
    public static final String CONFIRM = Permissions.ORDER_CONFIRM;
    public static final String CANCEL = Permissions.ORDER_CANCEL;
    public static final String HANDOVER_SHIPPING = Permissions.ORDER_HANDOVER_SHIPPING;
    public static final String HIDE = Permissions.ORDER_HIDE;
    public static final String RESTORE = Permissions.ORDER_RESTORE;
    public static final String CONTACT_CUSTOMER = Permissions.ORDER_CONTACT_CUSTOMER;
    public static final String SUPPORT_CHAT = Permissions.ORDER_SUPPORT_CHAT;
    /** Sửa câu trả lời chính sách của bot. */
    public static final String SUPPORT_FAQ_MANAGE = Permissions.SUPPORT_FAQ_MANAGE;
    /** Xác nhận nhận hàng hoàn cho đơn do nhân viên khác xử lý. */
    public static final String RETURN_OVERRIDE = Permissions.ORDER_RETURN_OVERRIDE;

    private OrderPermissions() {
    }
}
