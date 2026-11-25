package com.fashionsystem.fashion_system.notification;

import com.fashionsystem.fashion_system.realtime.RealtimeIdentity;
import java.time.Clock;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Builds the wire/event form of a notification request; shared by the Kafka and direct publishers. */
final class NotificationEvents {

    private NotificationEvents() {
    }

    static NotificationEvent from(NotificationRequest request, Clock clock) {
        Objects.requireNonNull(request, "request must not be null");
        List<RealtimeIdentity> recipients = request.recipientIdentities() == null
                ? List.of()
                : new LinkedHashSet<>(request.recipientIdentities()).stream()
                        .filter(Objects::nonNull)
                        .toList();
        if (recipients.isEmpty() || blank(request.type()) || blank(request.title()) || blank(request.message())) {
            throw new IllegalArgumentException("Notification requires recipients, type, title, and message");
        }
        return new NotificationEvent(
                1,
                UUID.randomUUID(),
                recipients,
                request.actorUserId(),
                request.type().trim(),
                request.title().trim(),
                request.message().trim(),
                request.entityType(),
                request.entityId(),
                request.actionUrl(),
                request.metadata(),
                clock.instant());
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
