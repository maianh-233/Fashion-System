package com.fashionsystem.fashion_system.promotion;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của PromotionUsage giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionUsageDto {
    private UUID id;
    private UUID promotionId;
    private UUID orderId;
    private UUID customerId;
    private LocalDateTime usedAt;
}
