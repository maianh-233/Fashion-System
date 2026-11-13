package com.fashionsystem.fashion_system.inventory;

import java.util.List;
import java.util.UUID;
import com.fashionsystem.fashion_system.organization.StoreInventoryStatisticsDto;

/** Scoped Inventory dashboard response with optional Global per-Store breakdown. */
public record InventoryStatisticsDto(
        String scope,
        UUID storeId,
        String storeName,
        StoreInventoryStatisticsDto totals,
        List<StoreInventoryStatisticsDto> byStore) {
}
