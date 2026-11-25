package com.fashionsystem.fashion_system.audit;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Used when Kafka is not available: writes the audit event straight into audit_log, doing what
 * {@link KafkaAuditEventConsumer} would do. The outbox + spool + reconciliation flow stays the same,
 * so a failed write is still retried by the outbox dispatcher.
 */
@Component
@ConditionalOnProperty(name = "audit.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class DirectAuditEventPublisher implements AuditEventPublisher {

    private final AuditLogConsumerPersistence persistence;

    public DirectAuditEventPublisher(AuditLogConsumerPersistence persistence) {
        this.persistence = persistence;
    }

    @Override
    public CompletionStage<Void> publish(AuditEvent event) {
        try {
            persistence.persist(event);
            return CompletableFuture.completedFuture(null);
        } catch (RuntimeException ex) {
            return CompletableFuture.failedFuture(ex);
        }
    }
}
