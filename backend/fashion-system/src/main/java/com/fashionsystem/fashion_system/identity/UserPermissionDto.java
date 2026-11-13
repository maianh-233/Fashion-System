package com.fashionsystem.fashion_system.identity;

import java.util.UUID;
import com.fashionsystem.fashion_system.identity.PermissionEffect;
import com.fashionsystem.fashion_system.identity.PermissionScope;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của UserPermission giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPermissionDto {
    private UUID userId;
    private UUID permissionId;
    private PermissionEffect effect;
    private PermissionScope scope;
}
