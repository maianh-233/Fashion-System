package com.fashionsystem.fashion_system.organization;

import com.fashionsystem.fashion_system.config.CacheNames;
import com.fashionsystem.fashion_system.config.CacheKeys;
import com.fashionsystem.fashion_system.organization.PositionDto;
import com.fashionsystem.fashion_system.organization.HierarchyImpactResponse;
import com.fashionsystem.fashion_system.organization.CreatePositionRequest;
import com.fashionsystem.fashion_system.organization.UpdatePositionRequest;
import com.fashionsystem.fashion_system.organization.Department;
import com.fashionsystem.fashion_system.organization.Position;
import com.fashionsystem.fashion_system.exception.BusinessException;
import com.fashionsystem.fashion_system.organization.PositionMapper;
import com.fashionsystem.fashion_system.organization.DepartmentRepository;
import com.fashionsystem.fashion_system.organization.PositionRepository;
import java.util.Locale;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fashionsystem.fashion_system.catalog.CatalogReadCacheService;

@Service
@com.fashionsystem.fashion_system.audit.BusinessAudit("POSITION")
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PositionService {
    private static final Set<String> SORT_FIELDS = Set.of("id", "code", "name", "active", "createdAt", "updatedAt");
    private final PositionRepository positionRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionMapper positionMapper;
    private final OrganizationHierarchyService hierarchyService;
    private final CatalogReadCacheService cacheReads;

    @Transactional
    @CacheEvict(cacheNames = CacheNames.POSITION_LIST, allEntries = true)
    public PositionDto create(CreatePositionRequest request) {
        Department department = requireActiveDepartment(request.departmentId());
        validateSalaryRange(request.minSalary(), request.maxSalary());
        ensureCodeAvailable(request.code());
        try {
            return positionMapper.toDto(
                    positionRepository.saveAndFlush(positionMapper.toEntity(request)), department);
        } catch (DataIntegrityViolationException exception) {
            throw BusinessException.conflict("Mã vị trí đã tồn tại");
        }
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheNames.POSITION_DETAIL, key = "#id")
    public PositionDto getById(UUID id) {
        Position position = requirePosition(id);
        return toDto(position);
    }

    @Transactional(readOnly = true)
    public Page<PositionDto> getList(String keyword, UUID departmentId, Boolean active, Pageable pageable) {
        validateSort(pageable);
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        return cacheReads.positions(CacheKeys.of("list", normalizedKeyword, departmentId, active, pageable),
                () -> positionRepository.search(normalizedKeyword, departmentId, active, pageable)
                        .map(this::toDto)).toPage();
    }

    /** Lấy đầy đủ vị trí để nhúng vào màn hình chi tiết phòng ban. */
    @Transactional(readOnly = true)
    public List<PositionDto> getByDepartment(UUID departmentId) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> BusinessException.notFound("Phòng ban không tồn tại"));
        return cacheReads.positions(CacheKeys.of("department", departmentId, Pageable.unpaged()),
                () -> new PageImpl<>(positionRepository.findAllByDepartmentIdOrderByNameAsc(departmentId)
                        .stream().map(position -> positionMapper.toDto(position, department)).toList()))
                .toPage().getContent();
    }

    @Transactional
    @Caching(put = @CachePut(cacheNames = CacheNames.POSITION_DETAIL, key = "#id"), evict =
            @CacheEvict(cacheNames = CacheNames.POSITION_LIST, allEntries = true))
    public PositionDto update(UUID id, UpdatePositionRequest request) {
        Position position = requirePosition(id);
        Department department = requireActiveDepartment(request.departmentId());
        validateSalaryRange(request.minSalary(), request.maxSalary());
        var impact = hierarchyService.analyzePositionChange(position, request.departmentId(), request.hierarchyLevel());
        if (!impact.isEmpty()) hierarchyService.confirmOrClear(impact, request.resetInvalidRelations());
        positionMapper.updateEntity(request, position);
        return positionMapper.toDto(positionRepository.save(position), department);
    }

    @Transactional(readOnly = true)
    public HierarchyImpactResponse getHierarchyImpact(UUID id, UUID departmentId, Integer hierarchyLevel) {
        Position position = requirePosition(id);
        requireActiveDepartment(departmentId);
        return hierarchyService.analyzePositionChange(position, departmentId, hierarchyLevel).toResponse();
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(cacheNames = CacheNames.POSITION_DETAIL, key = "#id"),
            @CacheEvict(cacheNames = CacheNames.POSITION_LIST, allEntries = true)})
    public void delete(UUID id) {
        Position position = requirePosition(id);
        position.setActive(false);
        positionRepository.save(position);
    }

    @Transactional
    @Caching(put = @CachePut(cacheNames = CacheNames.POSITION_DETAIL, key = "#id"), evict =
            @CacheEvict(cacheNames = CacheNames.POSITION_LIST, allEntries = true))
    public PositionDto restore(UUID id) {
        Position position = requirePosition(id);
        Department department = requireActiveDepartment(position.getDepartmentId());
        position.setActive(true);
        return positionMapper.toDto(positionRepository.save(position), department);
    }

    private PositionDto toDto(Position position) {
        Department department = departmentRepository.findById(position.getDepartmentId()).orElse(null);
        return positionMapper.toDto(position, department);
    }
    private Position requirePosition(UUID id) {
        return positionRepository.findById(id).orElseThrow(() -> BusinessException.notFound("Vị trí không tồn tại"));
    }
    private Department requireActiveDepartment(UUID id) {
        return departmentRepository.findById(id).filter(item -> Boolean.TRUE.equals(item.getActive()))
                .orElseThrow(() -> BusinessException.badRequest("Phòng ban không tồn tại hoặc đã ngừng hoạt động"));
    }
    private void ensureCodeAvailable(String code) {
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (positionRepository.existsByCode(normalized)) {
            throw BusinessException.conflict("Mã vị trí đã tồn tại");
        }
    }
    private void validateSalaryRange(Long minSalary, Long maxSalary) {
        if (maxSalary < minSalary) {
            throw BusinessException.badRequest("Lương tối đa phải lớn hơn hoặc bằng lương tối thiểu");
        }
    }
    private void validateSort(Pageable pageable) {
        if (pageable.getSort().stream().anyMatch(order -> !SORT_FIELDS.contains(order.getProperty())))
            throw BusinessException.badRequest("Trường sắp xếp vị trí không hợp lệ");
    }
}
