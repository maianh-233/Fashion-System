package com.fashionsystem.fashion_system.security;

/**
 * Mã quyền (bảng {@code permissions.code}) dùng trong {@code @PreAuthorize} và các kiểm tra quyền.
 * Là hằng {@code String} compile-time nên dùng được trong annotation:
 * {@code @PreAuthorize("hasAuthority('" + Permissions.ORDER_VIEW + "')")}.
 * Giá trị phải khớp với dữ liệu seed trong migration; thêm quyền mới thì thêm hằng ở đây.
 */
public final class Permissions {

    // ATTENDANCE
    public static final String ATTENDANCE_ADMIN = "ATTENDANCE_ADMIN";
    public static final String ATTENDANCE_EXPORT = "ATTENDANCE_EXPORT";
    public static final String ATTENDANCE_MANAGE = "ATTENDANCE_MANAGE";
    public static final String ATTENDANCE_VIEW = "ATTENDANCE_VIEW";

    // AUTHORIZATION
    public static final String AUTHORIZATION_MANAGE = "AUTHORIZATION_MANAGE";

    // BRAND
    public static final String BRAND_CREATE = "BRAND_CREATE";
    public static final String BRAND_DELETE = "BRAND_DELETE";
    public static final String BRAND_UPDATE = "BRAND_UPDATE";
    public static final String BRAND_VIEW = "BRAND_VIEW";

    // CATEGORY
    public static final String CATEGORY_CREATE = "CATEGORY_CREATE";
    public static final String CATEGORY_DELETE = "CATEGORY_DELETE";
    public static final String CATEGORY_UPDATE = "CATEGORY_UPDATE";
    public static final String CATEGORY_VIEW = "CATEGORY_VIEW";

    // COLLECTION
    public static final String COLLECTION_CREATE = "COLLECTION_CREATE";
    public static final String COLLECTION_DELETE = "COLLECTION_DELETE";
    public static final String COLLECTION_UPDATE = "COLLECTION_UPDATE";
    public static final String COLLECTION_VIEW = "COLLECTION_VIEW";

    // CONTENT (nội dung trang khách hàng)
    public static final String CONTENT_MANAGE = "CONTENT_MANAGE";
    public static final String CONTENT_PUBLISH = "CONTENT_PUBLISH";
    public static final String CONTENT_VIEW = "CONTENT_VIEW";

    // CUSTOMER
    public static final String CUSTOMER_CREATE = "CUSTOMER_CREATE";
    public static final String CUSTOMER_DELETE = "CUSTOMER_DELETE";
    public static final String CUSTOMER_STATUS_MANAGE = "CUSTOMER_STATUS_MANAGE";
    public static final String CUSTOMER_TIER_MANAGE = "CUSTOMER_TIER_MANAGE";
    public static final String CUSTOMER_UPDATE = "CUSTOMER_UPDATE";
    public static final String CUSTOMER_VIEW = "CUSTOMER_VIEW";

    // DASHBOARD
    public static final String DASHBOARD_VIEW = "DASHBOARD_VIEW";

    // DEPARTMENT
    public static final String DEPARTMENT_CREATE = "DEPARTMENT_CREATE";
    public static final String DEPARTMENT_DELETE = "DEPARTMENT_DELETE";
    public static final String DEPARTMENT_UPDATE = "DEPARTMENT_UPDATE";
    public static final String DEPARTMENT_VIEW = "DEPARTMENT_VIEW";

    // EXPORT
    public static final String EXPORT_RECEIPT = "EXPORT_RECEIPT";
    public static final String EXPORT_RECEIPT_APPROVE = "EXPORT_RECEIPT_APPROVE";
    public static final String EXPORT_RECEIPT_CANCEL = "EXPORT_RECEIPT_CANCEL";
    public static final String EXPORT_RECEIPT_COMPLETE = "EXPORT_RECEIPT_COMPLETE";
    public static final String EXPORT_RECEIPT_CONFIRM = "EXPORT_RECEIPT_CONFIRM";
    public static final String EXPORT_RECEIPT_CREATE = "EXPORT_RECEIPT_CREATE";
    public static final String EXPORT_RECEIPT_DELETE = "EXPORT_RECEIPT_DELETE";
    public static final String EXPORT_RECEIPT_UPDATE = "EXPORT_RECEIPT_UPDATE";
    public static final String EXPORT_RECEIPT_VIEW = "EXPORT_RECEIPT_VIEW";

    // IMPORT
    public static final String IMPORT_RECEIPT = "IMPORT_RECEIPT";
    public static final String IMPORT_RECEIPT_APPROVE = "IMPORT_RECEIPT_APPROVE";
    public static final String IMPORT_RECEIPT_CANCEL = "IMPORT_RECEIPT_CANCEL";
    public static final String IMPORT_RECEIPT_COMPLETE = "IMPORT_RECEIPT_COMPLETE";
    public static final String IMPORT_RECEIPT_CONFIRM = "IMPORT_RECEIPT_CONFIRM";
    public static final String IMPORT_RECEIPT_CREATE = "IMPORT_RECEIPT_CREATE";
    public static final String IMPORT_RECEIPT_DELETE = "IMPORT_RECEIPT_DELETE";
    public static final String IMPORT_RECEIPT_UPDATE = "IMPORT_RECEIPT_UPDATE";
    public static final String IMPORT_RECEIPT_VIEW = "IMPORT_RECEIPT_VIEW";

    // INVENTORY
    public static final String INVENTORY_ADJUST = "INVENTORY_ADJUST";
    public static final String INVENTORY_VIEW = "INVENTORY_VIEW";

    // LEAVE
    public static final String LEAVE_APPROVE = "LEAVE_APPROVE";
    public static final String LEAVE_REQUEST = "LEAVE_REQUEST";
    public static final String LEAVE_VIEW = "LEAVE_VIEW";

    // LOG
    public static final String LOG_VIEW = "LOG_VIEW";

    // MARKETING
    public static final String MARKETING_CAMPAIGN_APPROVE = "MARKETING_CAMPAIGN_APPROVE";
    public static final String MARKETING_CAMPAIGN_MANAGE = "MARKETING_CAMPAIGN_MANAGE";
    public static final String MARKETING_CAMPAIGN_VIEW = "MARKETING_CAMPAIGN_VIEW";

    // ORDER
    public static final String ORDER_CANCEL = "ORDER_CANCEL";
    public static final String ORDER_CONFIRM = "ORDER_CONFIRM";
    public static final String ORDER_CONTACT_CUSTOMER = "ORDER_CONTACT_CUSTOMER";
    public static final String ORDER_CREATE = "ORDER_CREATE";
    public static final String ORDER_DELETE = "ORDER_DELETE";
    public static final String ORDER_HANDOVER_SHIPPING = "ORDER_HANDOVER_SHIPPING";
    public static final String ORDER_HIDE = "ORDER_HIDE";
    public static final String ORDER_RESTORE = "ORDER_RESTORE";
    public static final String ORDER_RETURN_OVERRIDE = "ORDER_RETURN_OVERRIDE";
    public static final String ORDER_SUPPORT = "ORDER_SUPPORT";
    public static final String ORDER_SUPPORT_CHAT = "ORDER_SUPPORT_CHAT";
    public static final String ORDER_UPDATE = "ORDER_UPDATE";
    public static final String ORDER_VIEW = "ORDER_VIEW";

    // PAYROLL
    public static final String PAYROLL_ADMIN = "PAYROLL_ADMIN";
    public static final String PAYROLL_APPROVE = "PAYROLL_APPROVE";
    public static final String PAYROLL_EXPORT = "PAYROLL_EXPORT";
    public static final String PAYROLL_MANAGE = "PAYROLL_MANAGE";
    public static final String PAYROLL_PAY = "PAYROLL_PAY";
    public static final String PAYROLL_VIEW = "PAYROLL_VIEW";

    // POSITION
    public static final String POSITION_CREATE = "POSITION_CREATE";
    public static final String POSITION_DELETE = "POSITION_DELETE";
    public static final String POSITION_UPDATE = "POSITION_UPDATE";
    public static final String POSITION_VIEW = "POSITION_VIEW";

    // PRODUCT
    public static final String PRODUCT_CREATE = "PRODUCT_CREATE";
    public static final String PRODUCT_DELETE = "PRODUCT_DELETE";
    public static final String PRODUCT_UPDATE = "PRODUCT_UPDATE";
    public static final String PRODUCT_VARIANT_CREATE = "PRODUCT_VARIANT_CREATE";
    public static final String PRODUCT_VARIANT_DELETE = "PRODUCT_VARIANT_DELETE";
    public static final String PRODUCT_VARIANT_UPDATE = "PRODUCT_VARIANT_UPDATE";
    public static final String PRODUCT_VARIANT_VIEW = "PRODUCT_VARIANT_VIEW";
    public static final String PRODUCT_VIEW = "PRODUCT_VIEW";

    // PROMOTION
    public static final String PROMOTION_CREATE = "PROMOTION_CREATE";
    public static final String PROMOTION_DELETE = "PROMOTION_DELETE";
    public static final String PROMOTION_UPDATE = "PROMOTION_UPDATE";
    public static final String PROMOTION_VIEW = "PROMOTION_VIEW";

    // RECRUITMENT
    public static final String RECRUITMENT_ADMIN = "RECRUITMENT_ADMIN";
    public static final String RECRUITMENT_APPROVE = "RECRUITMENT_APPROVE";
    public static final String RECRUITMENT_EVALUATE = "RECRUITMENT_EVALUATE";
    public static final String RECRUITMENT_MANAGE = "RECRUITMENT_MANAGE";
    public static final String RECRUITMENT_VIEW = "RECRUITMENT_VIEW";

    // REFUND
    public static final String REFUND_MANAGE = "REFUND_MANAGE";

    // RETURN
    public static final String RETURN_MANAGE = "RETURN_MANAGE";
    public static final String RETURN_VIEW = "RETURN_VIEW";

    // REVIEW
    public static final String REVIEW_MANAGE = "REVIEW_MANAGE";
    public static final String REVIEW_VIEW = "REVIEW_VIEW";

    // ROLE
    public static final String ROLE_ASSIGN = "ROLE_ASSIGN";
    public static final String ROLE_CREATE = "ROLE_CREATE";
    public static final String ROLE_DELETE = "ROLE_DELETE";
    public static final String ROLE_UPDATE = "ROLE_UPDATE";
    public static final String ROLE_VIEW = "ROLE_VIEW";

    // SALARY
    public static final String SALARY_MANAGE = "SALARY_MANAGE";
    public static final String SALARY_VIEW = "SALARY_VIEW";

    // SETTINGS
    public static final String SETTINGS_MANAGE = "SETTINGS_MANAGE";

    // SHIFT
    public static final String SHIFT_MANAGE = "SHIFT_MANAGE";
    public static final String SHIFT_VIEW = "SHIFT_VIEW";

    // STATISTICS
    public static final String STATISTICS_EXPORT = "STATISTICS_EXPORT";
    public static final String STATISTICS_VIEW = "STATISTICS_VIEW";

    // STOCKTAKE
    public static final String STOCKTAKE_APPROVE = "STOCKTAKE_APPROVE";
    public static final String STOCKTAKE_COUNT = "STOCKTAKE_COUNT";
    public static final String STOCKTAKE_VIEW = "STOCKTAKE_VIEW";

    // STORE
    public static final String STORE_CREATE = "STORE_CREATE";
    public static final String STORE_DELETE = "STORE_DELETE";
    public static final String STORE_UPDATE = "STORE_UPDATE";
    public static final String STORE_VIEW = "STORE_VIEW";

    // SUPPLIER
    public static final String SUPPLIER_CREATE = "SUPPLIER_CREATE";
    public static final String SUPPLIER_DELETE = "SUPPLIER_DELETE";
    public static final String SUPPLIER_UPDATE = "SUPPLIER_UPDATE";
    public static final String SUPPLIER_VIEW = "SUPPLIER_VIEW";

    // SUPPORT
    public static final String SUPPORT_FAQ_MANAGE = "SUPPORT_FAQ_MANAGE";

    // TAG
    public static final String TAG_CREATE = "TAG_CREATE";
    public static final String TAG_DELETE = "TAG_DELETE";
    public static final String TAG_UPDATE = "TAG_UPDATE";
    public static final String TAG_VIEW = "TAG_VIEW";

    // TASK
    public static final String TASK_ASSIGN = "TASK_ASSIGN";
    public static final String TASK_CREATE = "TASK_CREATE";
    public static final String TASK_DELETE = "TASK_DELETE";
    public static final String TASK_REPORT = "TASK_REPORT";
    public static final String TASK_UPDATE = "TASK_UPDATE";
    public static final String TASK_VIEW = "TASK_VIEW";

    // TRANSFER
    public static final String TRANSFER_MANAGE = "TRANSFER_MANAGE";
    public static final String TRANSFER_VIEW = "TRANSFER_VIEW";

    // USER
    public static final String USER_CREATE = "USER_CREATE";
    public static final String USER_CREATE_ADMIN = "USER_CREATE_ADMIN";
    public static final String USER_DELETE = "USER_DELETE";
    public static final String USER_UPDATE = "USER_UPDATE";
    public static final String USER_VIEW = "USER_VIEW";

    private Permissions() {
    }
}
