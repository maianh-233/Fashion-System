package com.fashionsystem.fashion_system.notification;

import com.fashionsystem.fashion_system.realtime.RealtimePublisher;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notification.kafka.enabled", havingValue = "true")
public class NotificationConsumer {

    private final NotificationDelivery delivery;

    public NotificationConsumer(NotificationPersistenceService persistenceService, RealtimePublisher realtimePublisher) {
        this.delivery = new NotificationDelivery(persistenceService, realtimePublisher);
    }

    @KafkaListener(
            topics = "${notification.kafka.topic:fashion.notifications}",
            containerFactory = "notificationKafkaListenerContainerFactory")
    public void consume(NotificationEvent event, Acknowledgment acknowledgment) {
        delivery.deliver(event);
        acknowledgment.acknowledge();
    }
}
