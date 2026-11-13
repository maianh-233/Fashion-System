package com.fashionsystem.fashion_system.customer;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của UserTier giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserTierDto {
    private UUID id;
    private UUID customerId;
    private UUID tierId;
    private LocalDateTime assignedAt;
    private LocalDateTime expiresAt;
    private String note;
}
