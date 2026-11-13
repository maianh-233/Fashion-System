package com.fashionsystem.fashion_system.repository;

import com.fashionsystem.fashion_system.entity.CustomerActivityLog;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho CustomerActivityLog.
 */
public interface CustomerActivityLogRepository extends BaseRepository<CustomerActivityLog, UUID> {
}
