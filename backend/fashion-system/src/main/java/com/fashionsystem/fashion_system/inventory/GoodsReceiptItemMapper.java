package com.fashionsystem.fashion_system.inventory;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptItemDto;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptItem;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
@Component
public class GoodsReceiptItemMapper {
    public GoodsReceiptItemDto toDto(GoodsReceiptItem entity) {
        if (entity == null) return null;
        var dto = new GoodsReceiptItemDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
