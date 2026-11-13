package com.fashionsystem.fashion_system.catalog;

import com.fashionsystem.fashion_system.catalog.ProductDto;
import com.fashionsystem.fashion_system.catalog.Product;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

/**
 * Mapper chuyển đổi hai chiều giữa {@link Product} và {@link ProductDto}.
 */
@Component
public class ProductMapper {
    public ProductDto toDto(Product entity) {
        if (entity == null) {
            return null;
        }
        ProductDto dto = new ProductDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    public Product toEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }
        Product entity = new Product();
        entity.setCreatedAt(LocalDateTime.now());
        entity.setImageUrl("");
        updateEntity(dto, entity);
        return entity;
    }

    public void updateEntity(ProductDto dto, Product entity) {
        entity.setBrandId(dto.getBrandId());
        entity.setCollectionId(dto.getCollectionId());
        entity.setCategoryId(dto.getCategoryId());
        entity.setName(dto.getName().trim());
        entity.setDescription(dto.getDescription());
        entity.setMaterial(trimToNull(dto.getMaterial()));
        entity.setFit(trimToNull(dto.getFit()));
        entity.setGender(normalizeUpper(dto.getGender()));
        entity.setStatus(dto.getStatus() == null || dto.getStatus().isBlank()
                ? "DRAFT" : normalizeUpper(dto.getStatus()));
        if (entity.getId() != null) entity.setUpdatedAt(LocalDateTime.now());
    }

    private String normalizeSlug(String value) {
        String normalized = trimToNull(value);
        return normalized == null ? null : normalized.toLowerCase(Locale.ROOT);
    }

    private String normalizeUpper(String value) {
        String normalized = trimToNull(value);
        return normalized == null ? null : normalized.toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
