package com.fashionsystem.fashion_system.repository;

import com.fashionsystem.fashion_system.entity.InternalChatMessage;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

/**
 * Cung cấp các thao tác CRUD cơ bản cho InternalChatMessage.
 */
public interface InternalChatMessageRepository extends BaseRepository<InternalChatMessage, UUID> {
}
