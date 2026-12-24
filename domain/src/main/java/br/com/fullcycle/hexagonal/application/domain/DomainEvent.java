package br.com.fullcycle.hexagonal.application.domain;

import java.time.Instant;

public interface DomainEvent {
    String domainEventId();
    String type();
    Instant occurredOn();
}
