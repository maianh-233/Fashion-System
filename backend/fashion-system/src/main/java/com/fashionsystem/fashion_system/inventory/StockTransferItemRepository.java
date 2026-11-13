package com.fashionsystem.fashion_system.inventory;

import com.fashionsystem.fashion_system.inventory.StockTransferItem;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface StockTransferItemRepository extends BaseRepository<StockTransferItem, UUID> {
    List<StockTransferItem> findAllByTransferIdIn(Collection<UUID> transferIds);
}
