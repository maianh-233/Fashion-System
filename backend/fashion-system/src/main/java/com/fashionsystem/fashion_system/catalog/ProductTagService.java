package com.fashionsystem.fashion_system.catalog;

import com.fashionsystem.fashion_system.catalog.ProductTagDto;
import com.fashionsystem.fashion_system.config.CacheNames;
import com.fashionsystem.fashion_system.config.CacheKeys;
import com.fashionsystem.fashion_system.catalog.ProductTag;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.catalog.ProductTagMapper;
import com.fashionsystem.fashion_system.catalog.ProductTagRepository;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cung cấp nghiệp vụ quản lý nhãn sản phẩm. */
@Service
@com.fashionsystem.fashion_system.audit.BusinessAudit("PRODUCT")
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductTagService {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "createdAt");

    private final ProductTagRepository tagRepository;
    private final ProductTagMapper tagMapper;
    private final CatalogReadCacheService cacheReads;

    /**
     * Tạo nhãn sản phẩm với tên duy nhất không phân biệt hoa thường.
     */
    @Transactional
    @CacheEvict(cacheNames = CacheNames.PRODUCT_TAG_LIST, allEntries = true)
    public ProductTagDto create(ProductTagDto request) {
        ensureNameAvailable(request.getName(), null);
        ProductTag entity = tagMapper.toEntity(request);
        entity.setActive(true);
        try {
            return tagMapper.toDto(tagRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            throw BusinessException.conflict("Tag này đã tồn tại");
        }
    }

    /**
     * Lấy chi tiết nhãn sản phẩm theo ID.
     */
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.PRODUCT_TAG_DETAIL, key = "#id")
    public ProductTagDto getById(UUID id) {
        return tagMapper.toDto(requireTag(id));
    }

    /**
     * Lấy danh sách nhãn với tìm kiếm, sắp xếp và phân trang.
     */
    @Transactional(readOnly = true)
    public Page<ProductTagDto> getList(String keyword, Boolean active, Pageable pageable) {
        validateSort(pageable);
        String normalizedKeyword = trimToEmpty(keyword);
        return cacheReads.productTags(CacheKeys.of(normalizedKeyword, active, pageable),
                () -> tagRepository.search(normalizedKeyword, active, pageable).map(tagMapper::toDto))
                .toPage();
    }

    /**
     * Cập nhật tên nhãn sản phẩm.
     */
    @Transactional
    @Caching(put = @CachePut(cacheNames = CacheNames.PRODUCT_TAG_DETAIL, key = "#id"), evict =
            @CacheEvict(cacheNames = {CacheNames.PRODUCT_TAG_LIST, CacheNames.PRODUCT_LIST}, allEntries = true))
    public ProductTagDto update(UUID id, ProductTagDto request) {
        ProductTag entity = requireTag(id);
        ensureNameAvailable(request.getName(), id);
        tagMapper.updateEntity(request, entity);
        try {
            return tagMapper.toDto(tagRepository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            throw BusinessException.conflict("Tag này đã tồn tại");
        }
    }

    /**
     * Xóa nhãn nếu chưa được gắn với sản phẩm.
     */
    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.PRODUCT_TAG_DETAIL, key = "#id"),
            @CacheEvict(cacheNames = {CacheNames.PRODUCT_TAG_LIST, CacheNames.PRODUCT_LIST}, allEntries = true)})
    public void delete(UUID id) {
        ProductTag entity = requireTag(id);
        entity.setActive(false);
        tagRepository.save(entity);
    }

    @Transactional
    @Caching(put = @CachePut(cacheNames = CacheNames.PRODUCT_TAG_DETAIL, key = "#id"), evict =
            @CacheEvict(cacheNames = {CacheNames.PRODUCT_TAG_LIST, CacheNames.PRODUCT_LIST}, allEntries = true))
    public ProductTagDto restore(UUID id) {
        ProductTag entity = requireTag(id);
        entity.setActive(true);
        return tagMapper.toDto(tagRepository.save(entity));
    }

    private ProductTag requireTag(UUID id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Nhãn sản phẩm không tồn tại"));
    }

    private void ensureNameAvailable(String name, UUID excludedId) {
        String normalized = name.trim();
        boolean exists = excludedId == null
                ? tagRepository.existsByNameIgnoreCase(normalized)
                : tagRepository.existsByNameIgnoreCaseAndIdNot(normalized, excludedId);
        if (exists) throw BusinessException.conflict("Tên nhãn sản phẩm đã tồn tại");
    }

    private void validateSort(Pageable pageable) {
        boolean invalid = pageable.getSort().stream()
                .anyMatch(order -> !ALLOWED_SORT_FIELDS.contains(order.getProperty()));
        if (invalid) throw BusinessException.badRequest("Trường sắp xếp nhãn không hợp lệ");
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
