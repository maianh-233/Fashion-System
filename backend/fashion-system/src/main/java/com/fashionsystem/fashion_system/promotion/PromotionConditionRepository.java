package com.fashionsystem.fashion_system.promotion;

import com.fashionsystem.fashion_system.promotion.PromotionCondition;
import java.util.UUID;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho PromotionCondition.
 */
public interface PromotionConditionRepository extends BaseRepository<PromotionCondition, UUID> {
    Optional<PromotionCondition> findByIdAndPromotionId(UUID id, UUID promotionId);
    Page<PromotionCondition> findAllByPromotionId(UUID promotionId, Pageable pageable);
}
