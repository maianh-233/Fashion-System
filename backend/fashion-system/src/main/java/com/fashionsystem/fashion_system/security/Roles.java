package com.fashionsystem.fashion_system.security;

/** Mã role dùng trong {@code hasRole}/{@code hasAnyRole} và authority dạng {@code ROLE_*}. */
public final class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String CUSTOMER = "CUSTOMER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    public static final String SUPER_ADMIN = "SUPER_ADMIN";

    private Roles() {
    }
}
