package com.fashionsystem.fashion_system.inventory;
import com.fashionsystem.fashion_system.inventory.GoodsIssueDto;
import com.fashionsystem.fashion_system.inventory.GoodsIssue;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
@Component
public class GoodsIssueMapper {
    public GoodsIssueDto toDto(GoodsIssue entity) {
        if (entity == null) return null;
        var dto = new GoodsIssueDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }
}
