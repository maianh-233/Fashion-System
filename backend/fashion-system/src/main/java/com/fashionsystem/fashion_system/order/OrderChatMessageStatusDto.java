package com.fashionsystem.fashion_system.order;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của OrderChatMessageStatus giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderChatMessageStatusDto {
    private UUID messageId;
    private UUID userId;
    private String status;
    private LocalDateTime updatedAt;
}

