package br.com.fullcycle.hexagonal.infrastructure.repositories;

import br.com.fullcycle.hexagonal.application.domain.event.Event;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.repositories.EventRepository;
import br.com.fullcycle.hexagonal.infrastructure.jpa.entities.EventEntity;
import br.com.fullcycle.hexagonal.infrastructure.jpa.entities.OutboxEntity;
import br.com.fullcycle.hexagonal.infrastructure.jpa.repositories.EventJpaRepository;
import br.com.fullcycle.hexagonal.infrastructure.jpa.repositories.OutboxJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
public class EventDatabaseRepository implements EventRepository {
    private final EventJpaRepository eventJpaRepository;
    private final OutboxJpaRepository outboxJpaRepository;
    private final ObjectMapper mapper;

    public EventDatabaseRepository(final EventJpaRepository eventJpaRepository, final OutboxJpaRepository outboxJpaRepository, final ObjectMapper mapper) {
        this.eventJpaRepository = Objects.requireNonNull(eventJpaRepository);
        this.outboxJpaRepository = Objects.requireNonNull(outboxJpaRepository);
        this.mapper = Objects.requireNonNull(mapper);
    }

    @Override
    public Optional<Event> eventOfId(final EventId anId) {
        return eventJpaRepository.findById(UUID.fromString(anId.value())).map(EventEntity::toEvent);
    }

    @Override
    @Transactional
    public Event create(final Event anEvent) {
        return save(anEvent);
    }

    @Override
    @Transactional
    public Event update(final Event anEvent) {
        return save(anEvent);
    }

    @Override
    public void deleteAll() {
        eventJpaRepository.deleteAll();
    }

    private Event save(final Event anEvent) {
        outboxJpaRepository.saveAll(anEvent.allDomainEvents().stream().map(e -> OutboxEntity.of(e, this::toJson)).toList());
        return eventJpaRepository.save(EventEntity.of(anEvent)).toEvent();
    }

    private String toJson(final Object value) {
        try {
            return mapper.writeValueAsString(value);
        } catch (final Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
