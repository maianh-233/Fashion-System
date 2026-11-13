package com.fashionsystem.fashion_system.repository;

import com.fashionsystem.fashion_system.entity.UserNotificationPreference;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho UserNotificationPreference.
 */
public interface UserNotificationPreferenceRepository extends BaseRepository<UserNotificationPreference, UUID> {
}
