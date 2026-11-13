package com.fashionsystem.fashion_system.organization;

import com.fashionsystem.fashion_system.organization.StoreStaff;
import java.util.UUID;
import java.util.Optional;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho StoreStaff.
 */
public interface StoreStaffRepository extends BaseRepository<StoreStaff, UUID> {
    Optional<StoreStaff> findByIdAndStoreId(UUID id, UUID storeId);
    Optional<StoreStaff> findByUserIdAndStoreId(UUID userId, UUID storeId);
    boolean existsByUserIdAndStoreIdAndActiveTrue(UUID userId, UUID storeId);
    boolean existsByUserIdAndStoreIdAndActiveTrueAndIdNot(UUID userId, UUID storeId, UUID id);
    List<StoreStaff> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    List<StoreStaff> findAllByUserIdAndActiveTrue(UUID userId);
    List<StoreStaff> findByUserId(UUID userId);

    @Query("""
            select s from StoreStaff s
            where (:storeId is null or s.storeId = :storeId)
              and (:userId is null or s.userId = :userId)
              and (:staffRole = '' or upper(coalesce(s.staffRole, '')) = :staffRole)
              and (:active is null or s.active = :active)
            """)
    Page<StoreStaff> search(
            @Param("storeId") UUID storeId,
            @Param("userId") UUID userId,
            @Param("staffRole") String staffRole,
            @Param("active") Boolean active,
            Pageable pageable);
}
