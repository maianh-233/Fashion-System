package com.fashionsystem.fashion_system.repository;

import com.fashionsystem.fashion_system.entity.NotificationLog;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho NotificationLog.
 */
public interface NotificationLogRepository extends BaseRepository<NotificationLog, UUID> {
}
