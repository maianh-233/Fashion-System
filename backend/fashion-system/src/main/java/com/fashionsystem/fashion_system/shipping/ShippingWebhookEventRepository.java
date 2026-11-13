package com.fashionsystem.fashion_system.shipping;

import com.fashionsystem.fashion_system.shipping.ShippingWebhookEvent;
import java.util.UUID;
import com.fashionsystem.fashion_system.common.BaseRepository;

public interface ShippingWebhookEventRepository extends BaseRepository<ShippingWebhookEvent, UUID> {
    boolean existsByProviderAndEventId(String provider, String eventId);
}
