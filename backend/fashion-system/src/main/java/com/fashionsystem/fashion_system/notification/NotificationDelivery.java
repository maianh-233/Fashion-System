package com.fashionsystem.fashion_system.notification;

import com.fashionsystem.fashion_system.realtime.RealtimeEvent;
import com.fashionsystem.fashion_system.realtime.RealtimePublisher;
import java.time.Instant;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;

/**
 * Final step of every notification: store it, then push it over realtime. Runs inside the Kafka
 * consumer when Kafka is enabled, or directly in-process when it is not.
 */
@Slf4j
final class NotificationDelivery {

    private final NotificationPersistenceService persistenceService;
    private final RealtimePublisher realtimePublisher;

    NotificationDelivery(NotificationPersistenceService persistenceService, RealtimePublisher realtimePublisher) {
        this.persistenceService = persistenceService;
        this.realtimePublisher = realtimePublisher;
    }

    void deliver(NotificationEvent event) {
        for (PersistedNotification persisted : persistenceService.persist(event)) {
            try {
                var notification = persisted.notification();
                realtimePublisher.sendToIdentity(
                        persisted.recipient(),
                        new RealtimeEvent<>(
                                1,
                                UUID.randomUUID(),
                                "NOTIFICATION_CREATED",
                                "NOTIFICATION",
                                persisted.recipient().accountType(),
                                persisted.recipient().accountId(),
                                notification,
                                Instant.now()));
            } catch (RuntimeException failure) {
                log.warn(
                        "Realtime notification delivery failed for persisted notification {}",
                        persisted.notification().id(),
                        failure);
            }
        }
    }
}
