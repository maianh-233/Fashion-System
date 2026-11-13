package com.fashionsystem.fashion_system.identity;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của AuthAuditLog giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthAuditLogDto {
    private UUID id;
    private UUID userId;
    private String action;
    private String description;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime createdAt;
}

