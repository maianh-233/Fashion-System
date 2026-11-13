package com.fashionsystem.fashion_system.catalog;

import com.fashionsystem.fashion_system.catalog.ProductTagDto;
import com.fashionsystem.fashion_system.catalog.ProductTag;
import java.time.LocalDateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * Mapper chuyển đổi hai chiều giữa {@link ProductTag} và {@link ProductTagDto}.
 */
@Component
public class ProductTagMapper {
    public ProductTagDto toDto(ProductTag entity) {
        if (entity == null) {
            return null;
        }
        ProductTagDto dto = new ProductTagDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public ProductTag toEntity(ProductTagDto dto) {
        if (dto == null) {
            return null;
        }
        ProductTag entity = new ProductTag();
        entity.setCreatedAt(LocalDateTime.now());
        updateEntity(dto, entity);
        return entity;
    }

    public void updateEntity(ProductTagDto dto, ProductTag entity) {
        entity.setName(dto.getName().trim());
    }
}
