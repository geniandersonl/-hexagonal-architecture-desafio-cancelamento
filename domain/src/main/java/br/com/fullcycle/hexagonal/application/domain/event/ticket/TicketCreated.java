package br.com.fullcycle.hexagonal.application.domain.event.ticket;

import br.com.fullcycle.hexagonal.application.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record TicketCreated(
        String domainEventId,
        String type,
        String ticketId,
        String eventId,
        String customerId,
        Instant occurredOn
) implements DomainEvent {

    public static final String EVENT_TYPE = "ticket.created";

    public TicketCreated(final String ticketId, final String eventId, final String customerId) {
        this(UUID.randomUUID().toString(), EVENT_TYPE, ticketId, eventId, customerId, Instant.now());
    }
}
