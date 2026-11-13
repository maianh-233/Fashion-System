package com.fashionsystem.fashion_system.identity;

import com.fashionsystem.fashion_system.identity.SocialProvider;

public interface SocialIdentityVerifier {
    boolean supports(SocialProvider provider);
    SocialProfile verify(String token);
}
