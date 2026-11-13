package com.fashionsystem.fashion_system.customer;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của CustomerActivityLog giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerActivityLogDto {
    private UUID id;
    private UUID customerId;
    private String action;
    private String entityType;
    private UUID entityId;
    private String metadata;
    private LocalDateTime createdAt;
}
