package br.com.fullcycle.hexagonal.infrastructure.jpa.entities;

import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.EventTicket;
import br.com.fullcycle.hexagonal.application.domain.event.EventTicketId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity(name = "EventTicket")
@Table(name = "events_tickets")
public class EventTicketEntity {

    @Id
    private UUID ticketId;

    private UUID customerId;

    private int ordering;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private EventEntity event;

    public EventTicketEntity() {}

    public EventTicketEntity(final UUID ticketId, final UUID customerId, final int ordering, final EventEntity event) {
        this.ticketId = ticketId;
        this.customerId = customerId;
        this.ordering = ordering;
        this.event = event;
    }

    public static EventTicketEntity of(final EventEntity event, final EventTicket ticket) {
        return new EventTicketEntity(UUID.fromString(ticket.eventTicketId().value()), UUID.fromString(ticket.customerId().value()), ticket.ordering(), event);
    }

    public EventTicket toEventTicket() {
        return new EventTicket(EventTicketId.with(ticketId.toString()), EventId.with(event.getId().toString()), CustomerId.with(customerId.toString()), ordering);
    }
}
