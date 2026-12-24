package br.com.fullcycle.hexagonal.application.domain.event;

import br.com.fullcycle.hexagonal.application.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record EventTicketReserved(
        String domainEventId,
        String type,
        String eventTicketId,
        String eventId,
        String customerId,
        Instant occurredOn
) implements DomainEvent {

    public static final String EVENT_TYPE = "event-ticket.reserved";

    public EventTicketReserved(final String eventTicketId, final String eventId, final String customerId) {
        this(UUID.randomUUID().toString(), EVENT_TYPE, eventTicketId, eventId, customerId, Instant.now());
    }
}
