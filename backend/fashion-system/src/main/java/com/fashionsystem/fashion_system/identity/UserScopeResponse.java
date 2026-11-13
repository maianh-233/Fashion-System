package com.fashionsystem.fashion_system.identity;

import java.util.UUID;

/** Safe frontend projection of the authenticated employee's identity scope. */
public record UserScopeResponse(String scope, UUID storeId, String storeCode, String storeName) {
}
