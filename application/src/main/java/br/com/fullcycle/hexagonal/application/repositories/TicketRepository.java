package br.com.fullcycle.hexagonal.application.repositories;

import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.TicketId;

import java.util.List;
import java.util.Optional;

public interface TicketRepository {

    Optional<Ticket> ticketOfId(TicketId anId);

    List<Ticket> ticketsByEventId(EventId anEventId);

    Ticket create(Ticket aTicket);

    Ticket update(Ticket aTicket);

    void deleteAll();
}
