package com.fashionsystem.fashion_system.catalog;

import com.fashionsystem.fashion_system.catalog.ProductAttributeDto;
import com.fashionsystem.fashion_system.catalog.ProductAttribute;
import java.time.LocalDateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * Mapper chuyển đổi hai chiều giữa {@link ProductAttribute} và {@link ProductAttributeDto}.
 */
@Component
public class ProductAttributeMapper {
    public ProductAttributeDto toDto(ProductAttribute entity) {
        if (entity == null) {
            return null;
        }
        ProductAttributeDto dto = new ProductAttributeDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public ProductAttribute toEntity(ProductAttributeDto dto) {
        if (dto == null) {
            return null;
        }
        ProductAttribute entity = new ProductAttribute();
        entity.setCreatedAt(LocalDateTime.now());
        updateEntity(dto, entity);
        return entity;
    }

    public void updateEntity(ProductAttributeDto dto, ProductAttribute entity) {
        entity.setAttributeName(dto.getAttributeName().trim());
        entity.setAttributeValue(dto.getAttributeValue().trim());
    }
}
