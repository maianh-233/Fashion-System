package com.fashionsystem.fashion_system.inventory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của GoodsIssue giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoodsIssueDto {
    private UUID id;
    @NotBlank @Size(max = 50)
    private String issueCode;
    @NotNull
    private UUID storeId;
    private UUID orderId;
    private UUID issuedBy;
    private UUID approvedBy;
    @NotBlank @Size(max = 50)
    private String issueType;
    private LocalDateTime issueDate;
    @Size(max = 50)
    private String status;
    private String note;
    private String cancelReason;
    private Integer totalQuantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime completedAt;
    private UUID completedBy;
    private UUID supplierId;
    private String reason;
    // Tên hiển thị, chỉ đọc; được điền bởi WarehouseDisplayNames.
    private String supplierName;
    private String issuedByName;
    private String approvedByName;
    private String completedByName;
}
