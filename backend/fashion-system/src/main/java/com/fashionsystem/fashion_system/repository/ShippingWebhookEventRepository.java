package com.fashionsystem.fashion_system.repository;

import com.fashionsystem.fashion_system.entity.ShippingWebhookEvent;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface ShippingWebhookEventRepository extends BaseRepository<ShippingWebhookEvent, UUID> {
    boolean existsByProviderAndEventId(String provider, String eventId);
}
