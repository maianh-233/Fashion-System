package com.fashionsystem.fashion_system.customer;

import com.fashionsystem.fashion_system.customer.CustomerActivityLog;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho CustomerActivityLog.
 */
public interface CustomerActivityLogRepository extends BaseRepository<CustomerActivityLog, UUID> {
}
