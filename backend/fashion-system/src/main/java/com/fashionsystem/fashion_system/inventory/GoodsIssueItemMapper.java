package com.fashionsystem.fashion_system.inventory;
import com.fashionsystem.fashion_system.inventory.GoodsIssueItemDto;
import com.fashionsystem.fashion_system.inventory.GoodsIssueItem;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
@Component
public class GoodsIssueItemMapper {
    public GoodsIssueItemDto toDto(GoodsIssueItem entity) {
        if (entity == null) return null;
        var dto = new GoodsIssueItemDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
