package com.fashionsystem.fashion_system.catalog;

import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO dùng để truyền dữ liệu của ProductImage giữa các tầng ứng dụng mà không làm lộ trực tiếp entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductImageDto {
    private UUID id;
    private UUID productVariantId;
    private String imageUrl;
    private String cloudinaryPublicId;
    private Boolean isPrimary;
    @Min(0)
    private Integer sortOrder;
    private LocalDateTime createdAt;
}
