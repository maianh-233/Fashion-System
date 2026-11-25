package com.fashionsystem.fashion_system.notification;

import com.fashionsystem.fashion_system.realtime.RealtimePublisher;
import java.time.Clock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Used when Kafka is not available (e.g. a free single-instance deploy): stores the notification and
 * pushes it over realtime right away, in-process. Same end result as the Kafka path, minus the queue.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "notification.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class DirectNotificationPublisher implements NotificationPublisher {

    private final NotificationDelivery delivery;
    private final Clock clock = Clock.systemUTC();

    public DirectNotificationPublisher(
            NotificationPersistenceService persistenceService, RealtimePublisher realtimePublisher) {
        this.delivery = new NotificationDelivery(persistenceService, realtimePublisher);
    }

    @Override
    public void publish(NotificationRequest request) {
        NotificationEvent event = NotificationEvents.from(request, clock);
        try {
            delivery.deliver(event);
        } catch (RuntimeException failure) {
            log.error("Direct notification delivery failed for event {}", event.eventId(), failure);
        }
    }
}
