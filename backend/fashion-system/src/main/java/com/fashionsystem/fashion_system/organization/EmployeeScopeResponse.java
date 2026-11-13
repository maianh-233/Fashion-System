package com.fashionsystem.fashion_system.organization;

import java.util.UUID;

public record EmployeeScopeResponse(String scope, UUID storeId, String storeCode, String storeName) {
}
