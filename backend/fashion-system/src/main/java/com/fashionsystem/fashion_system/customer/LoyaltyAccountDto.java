package com.fashionsystem.fashion_system.customer;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của LoyaltyAccount giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoyaltyAccountDto {
    private UUID customerId;
    private BigDecimal totalSpent;
    private Integer pointsBalance;
    private LocalDateTime updatedAt;
}
