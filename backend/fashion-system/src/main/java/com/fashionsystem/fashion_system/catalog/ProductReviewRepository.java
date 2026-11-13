package com.fashionsystem.fashion_system.catalog;

import com.fashionsystem.fashion_system.catalog.ProductReview;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface ProductReviewRepository extends BaseRepository<ProductReview, UUID> {
    boolean existsByOrderIdAndProductId(UUID orderId, UUID productId);
}
