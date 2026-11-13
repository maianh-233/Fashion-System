package com.fashionsystem.fashion_system.inventory;
import com.fashionsystem.fashion_system.inventory.GoodsReceiptDto;
import com.fashionsystem.fashion_system.inventory.GoodsReceipt;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
@Component
public class GoodsReceiptMapper {
    public GoodsReceiptDto toDto(GoodsReceipt entity) {
        if (entity == null) return null;
        var dto = new GoodsReceiptDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
