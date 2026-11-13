package com.fashionsystem.fashion_system.identity;

import com.fashionsystem.fashion_system.identity.PermissionScope;

public record PermissionCheckResponse(String permissionCode, PermissionScope requiredScope, boolean allowed) {
}
