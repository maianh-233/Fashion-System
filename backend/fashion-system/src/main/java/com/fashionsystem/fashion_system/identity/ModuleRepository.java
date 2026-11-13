package com.fashionsystem.fashion_system.identity;

import com.fashionsystem.fashion_system.identity.Module;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface ModuleRepository extends BaseRepository<Module, UUID> {
    Optional<Module> findByCode(String code);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, UUID id);
    List<Module> findAllByOrderBySortOrderAscCodeAsc();
    List<Module> findAllByActiveTrueOrderBySortOrderAscNameAsc();
}
