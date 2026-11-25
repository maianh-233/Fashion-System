package com.fashionsystem.fashion_system.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fashionsystem.fashion_system.realtime.RealtimeEvent;
import com.fashionsystem.fashion_system.realtime.RealtimeIdentity;
import com.fashionsystem.fashion_system.realtime.RealtimePublisher;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class DirectNotificationPublisherTest {

    private final NotificationPersistenceService persistence = mock(NotificationPersistenceService.class);
    private final RealtimePublisher realtime = mock(RealtimePublisher.class);
    private final DirectNotificationPublisher publisher = new DirectNotificationPublisher(persistence, realtime);

    @Test
    void persistsThenPushesWithoutKafka() {
        RealtimeIdentity recipient = RealtimeIdentity.user(UUID.randomUUID());
        ArgumentCaptor<NotificationEvent> captured = ArgumentCaptor.forClass(NotificationEvent.class);
        when(persistence.persist(captured.capture()))
                .thenAnswer(call -> List.of(new PersistedNotification(recipient, response())));

        publisher.publish(request(List.of(recipient, recipient)));

        NotificationEvent event = captured.getValue();
        assertThat(event.recipientIdentities()).containsExactly(recipient);
        assertThat(event.title()).isEqualTo("Title");
        var order = inOrder(persistence, realtime);
        order.verify(persistence).persist(any());
        order.verify(realtime).sendToIdentity(eq(recipient), any(RealtimeEvent.class));
    }

    @Test
    void storageFailureIsLoggedNotThrown() {
        when(persistence.persist(any())).thenThrow(new IllegalStateException("db down"));

        assertThatCode(() -> publisher.publish(request(List.of(RealtimeIdentity.user(UUID.randomUUID())))))
                .doesNotThrowAnyException();
        verifyNoInteractions(realtime);
    }

    @Test
    void rejectsRequestWithoutRecipientsLikeKafkaPath() {
        assertThatThrownBy(() -> publisher.publish(request(List.of())))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(persistence, realtime);
    }

    private NotificationRequest request(List<RealtimeIdentity> recipients) {
        return new NotificationRequest(
                recipients, UUID.randomUUID(), NotificationType.SYSTEM, " Title ", "Message",
                "SYSTEM", UUID.randomUUID(), "/admin", Map.of());
    }

    private NotificationResponse response() {
        return new NotificationResponse(
                UUID.randomUUID(), UUID.randomUUID(), NotificationType.SYSTEM, "Title", "Message",
                "SYSTEM", UUID.randomUUID(), "/admin", Map.of(), Instant.now(), false);
    }
}
