package com.fashionsystem.fashion_system.promotion;

import com.fashionsystem.fashion_system.promotion.FlashSaleItem;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface FlashSaleItemRepository extends BaseRepository<FlashSaleItem, UUID> {
    List<FlashSaleItem> findAllByFlashSaleIdIn(Collection<UUID> flashSaleIds);

    void deleteAllByFlashSaleId(UUID flashSaleId);
}
