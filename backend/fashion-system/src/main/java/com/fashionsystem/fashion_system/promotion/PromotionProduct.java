package com.fashionsystem.fashion_system.promotion;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity đại diện cho bảng {@code promotion_products}, dùng để ánh xạ và thao tác dữ liệu của bảng này qua JPA.
 */
@Entity
@Table(name = "promotion_products")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@IdClass(PromotionProductId.class)
public class PromotionProduct {
    /** Lưu mã khuyến mãi của bản ghi. */
    @Id
    @Column(name = "promotion_id", nullable = false)
    private UUID promotionId;

    /** Lưu mã sản phẩm của bản ghi. */
    @Id
    @Column(name = "product_id", nullable = false)
    private UUID productId;

}

