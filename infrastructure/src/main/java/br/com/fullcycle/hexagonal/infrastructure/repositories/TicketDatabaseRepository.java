package br.com.fullcycle.hexagonal.infrastructure.repositories;

import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.TicketId;
import br.com.fullcycle.hexagonal.application.repositories.TicketRepository;
import br.com.fullcycle.hexagonal.infrastructure.jpa.entities.OutboxEntity;
import br.com.fullcycle.hexagonal.infrastructure.jpa.entities.TicketEntity;
import br.com.fullcycle.hexagonal.infrastructure.jpa.repositories.OutboxJpaRepository;
import br.com.fullcycle.hexagonal.infrastructure.jpa.repositories.TicketJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Component
public class TicketDatabaseRepository implements TicketRepository {

    private final TicketJpaRepository ticketJpaRepository;
    private final OutboxJpaRepository outboxJpaRepository;
    private final ObjectMapper mapper;

    public TicketDatabaseRepository(
            final TicketJpaRepository ticketJpaRepository,
            final OutboxJpaRepository outboxJpaRepository,
            final ObjectMapper mapper
    ) {
        this.ticketJpaRepository = Objects.requireNonNull(ticketJpaRepository);
        this.outboxJpaRepository = Objects.requireNonNull(outboxJpaRepository);
        this.mapper = Objects.requireNonNull(mapper);
    }

    @Override
    public Optional<Ticket> ticketOfId(final TicketId anId) {
        Objects.requireNonNull(anId, "id cannot be null");
        return this.ticketJpaRepository.findById(UUID.fromString(anId.value()))
                .map(TicketEntity::toTicket);
    }

    @Override
    public List<Ticket> ticketsByEventId(final EventId anEventId) {
        Objects.requireNonNull(anEventId, "eventId cannot be null");
        return this.ticketJpaRepository.findAllByEventId(UUID.fromString(anEventId.value()))
                .stream()
                .map(TicketEntity::toTicket)
                .toList();
    }

    @Override
    @Transactional
    public Ticket create(final Ticket aTicket) {
        return save(aTicket);
    }

    @Override
    @Transactional
    public Ticket update(final Ticket aTicket) {
        return save(aTicket);
    }

    @Override
    public void deleteAll() {
        this.ticketJpaRepository.deleteAll();
    }

    private Ticket save(final Ticket aTicket) {
        this.outboxJpaRepository.saveAll(
                aTicket.allDomainEvents().stream()
                        .map(it -> OutboxEntity.of(it, this::toJson))
                        .toList()
        );
        return this.ticketJpaRepository.save(TicketEntity.of(aTicket)).toTicket();
    }

    private String toJson(final Object value) {
        try {
            return this.mapper.writeValueAsString(value);
        } catch (final Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
