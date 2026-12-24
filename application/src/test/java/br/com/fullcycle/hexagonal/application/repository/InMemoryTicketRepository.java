package br.com.fullcycle.hexagonal.application.repository;

import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.TicketId;
import br.com.fullcycle.hexagonal.application.repositories.TicketRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryTicketRepository implements TicketRepository {

    private final Map<String, Ticket> tickets;

    public InMemoryTicketRepository() {
        this.tickets = new HashMap<>();
    }

    @Override
    public Optional<Ticket> ticketOfId(final TicketId anId) {
        return Optional.ofNullable(this.tickets.get(Objects.requireNonNull(anId).value()));
    }

    @Override
    public List<Ticket> ticketsByEventId(final EventId anEventId) {
        Objects.requireNonNull(anEventId);
        return this.tickets.values().stream()
                .filter(ticket -> Objects.equals(ticket.eventId(), anEventId))
                .toList();
    }

    @Override
    public Ticket create(final Ticket aTicket) {
        this.tickets.put(aTicket.ticketId().value(), aTicket);
        return aTicket;
    }

    @Override
    public Ticket update(final Ticket aTicket) {
        this.tickets.put(aTicket.ticketId().value(), aTicket);
        return aTicket;
    }

    @Override
    public void deleteAll() {
        this.tickets.clear();
    }
}
