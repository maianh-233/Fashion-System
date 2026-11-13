package com.fashionsystem.fashion_system.payment;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của PaymentWebhookLog giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentWebhookLogDto {
    private UUID id;
    private String provider;
    private String eventType;
    private String payload;
    private Boolean processed;
    private LocalDateTime processedAt;
    private LocalDateTime createdAt;
}

