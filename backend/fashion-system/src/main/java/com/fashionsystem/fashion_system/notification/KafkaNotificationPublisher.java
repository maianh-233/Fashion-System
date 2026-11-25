package com.fashionsystem.fashion_system.notification;

import java.time.Clock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "notification.kafka.enabled", havingValue = "true")
public class KafkaNotificationPublisher implements NotificationPublisher {

    private final KafkaTemplate<String, NotificationEvent> kafkaTemplate;
    private final String topic;
    private final Clock clock;

    @Autowired
    public KafkaNotificationPublisher(
            @Qualifier("notificationKafkaTemplate") KafkaTemplate<String, NotificationEvent> kafkaTemplate,
            @Value("${notification.kafka.topic:fashion.notifications}") String topic) {
        this(kafkaTemplate, topic, Clock.systemUTC());
    }

    // A Clock bean would collide with the unqualified Clock injected by the audit pipeline.
    KafkaNotificationPublisher(
            KafkaTemplate<String, NotificationEvent> kafkaTemplate, String topic, Clock clock) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.clock = clock;
    }

    @Override
    public void publish(NotificationRequest request) {
        NotificationEvent event = NotificationEvents.from(request, clock);
        try {
            kafkaTemplate.send(topic, event.eventId().toString(), event)
                    .whenComplete((result, failure) -> {
                        if (failure != null) {
                            log.error("Notification Kafka publish failed for event {}", event.eventId(), failure);
                        }
                    });
        } catch (RuntimeException failure) {
            log.error("Notification Kafka publish failed synchronously for event {}", event.eventId(), failure);
        }
    }
}
