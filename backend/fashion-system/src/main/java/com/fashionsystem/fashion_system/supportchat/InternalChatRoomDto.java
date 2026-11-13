package com.fashionsystem.fashion_system.supportchat;

import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của InternalChatRoom giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalChatRoomDto {
    private UUID id;
    private UUID createdBy;
    private String roomType;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;
}

