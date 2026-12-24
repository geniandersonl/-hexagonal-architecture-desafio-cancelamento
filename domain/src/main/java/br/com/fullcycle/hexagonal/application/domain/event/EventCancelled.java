package br.com.fullcycle.hexagonal.application.domain.event;

import br.com.fullcycle.hexagonal.application.domain.DomainEvent;

import java.time.Instant;
import java.util.UUID;

public record EventCancelled(
        String domainEventId,
        String type,
        String eventId,
        Instant occurredOn
) implements DomainEvent {

    public static final String EVENT_TYPE = "event.cancelled";

    public EventCancelled(final String eventId) {
        this(
                UUID.randomUUID().toString(),
                EVENT_TYPE,
                eventId,
                Instant.now()
        );
    }

    @Override
    public String domainEventId() {
        return this.domainEventId;
    }

    @Override
    public String type() {
        return this.type;
    }

    @Override
    public Instant occurredOn() {
        return this.occurredOn;
    }
}
