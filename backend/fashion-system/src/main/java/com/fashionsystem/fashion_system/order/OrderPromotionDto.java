package com.fashionsystem.fashion_system.order;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của OrderPromotion giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderPromotionDto {
    private UUID id;
    private UUID orderId;
    private UUID promotionId;
    private String promotionCode;
    private BigDecimal discountAmount;
    private LocalDateTime createdAt;
}

