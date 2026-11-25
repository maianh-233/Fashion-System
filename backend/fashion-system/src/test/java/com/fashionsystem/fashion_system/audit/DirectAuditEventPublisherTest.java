package com.fashionsystem.fashion_system.audit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class DirectAuditEventPublisherTest {

    private final AuditLogConsumerPersistence persistence = mock(AuditLogConsumerPersistence.class);
    private final DirectAuditEventPublisher publisher = new DirectAuditEventPublisher(persistence);
    private final AuditEvent event = AuditEvent.builder().eventId(UUID.randomUUID()).action("CREATE").build();

    @Test
    void writes_audit_log_directly_when_kafka_is_off() {
        var delivery = publisher.publish(event).toCompletableFuture();

        verify(persistence).persist(event);
        assertThat(delivery).isCompletedWithValue(null);
    }

    @Test
    void storage_failure_is_returned_so_outbox_retries() {
        when(persistence.persist(event)).thenThrow(new IllegalStateException("db down"));

        var delivery = publisher.publish(event).toCompletableFuture();

        assertThatThrownBy(delivery::join).hasRootCauseMessage("db down");
    }
}
