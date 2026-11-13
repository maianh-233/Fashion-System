package com.fashionsystem.fashion_system.identity;

import com.fashionsystem.fashion_system.identity.SocialProvider;

/** Hồ sơ tối thiểu đã được backend xác minh với nhà cung cấp. */
public record SocialProfile(
        SocialProvider provider, String providerUserId, String email, String fullName, String avatar) {
}
