package com.fashionsystem.fashion_system.organization;

import com.fashionsystem.fashion_system.organization.Store;
import java.util.UUID;
import com.fashionsystem.fashion_system.identity.UserScope;

public record EmployeeDataScope(
        Kind kind,
        UUID storeId,
        String storeCode,
        String storeName,
        String permissionCode) {

    public enum Kind {
        ALL,
        STORE
    }

    public static EmployeeDataScope all(String permissionCode) {
        return new EmployeeDataScope(Kind.ALL, null, null, null, permissionCode);
    }

    public static EmployeeDataScope store(Store store, String permissionCode) {
        return new EmployeeDataScope(
                Kind.STORE, store.getId(), store.getCode(), store.getName(), permissionCode);
    }

    /** Reuses the shared identity scope without reloading the Store. */
    public static EmployeeDataScope store(UserScope scope, String permissionCode) {
        return new EmployeeDataScope(
                Kind.STORE, scope.storeId(), scope.storeCode(), scope.storeName(), permissionCode);
    }

    public boolean isGlobal() {
        return kind == Kind.ALL;
    }
}
