package com.fashionsystem.fashion_system.content;

import com.fashionsystem.fashion_system.security.AuthenticatedUser;
import com.fashionsystem.fashion_system.security.Permissions;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

/** Người thao tác cùng quyền soạn / duyệt nội dung, đọc từ authorities của phiên đăng nhập. */
record ContentActor(UUID id, boolean canManage, boolean canPublish) {
    static ContentActor of(Authentication authentication) {
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        boolean manage = false;
        boolean publish = false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String code = authority.getAuthority();
            if (Permissions.CONTENT_MANAGE.equals(code)) manage = true;
            if (Permissions.CONTENT_PUBLISH.equals(code)) publish = true;
        }
        return new ContentActor(user.userId(), manage, publish);
    }
}
