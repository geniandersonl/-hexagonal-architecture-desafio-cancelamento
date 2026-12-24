package br.com.fullcycle.hexagonal.application.domain.event;

import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;

public class EventTicket {
    private final EventTicketId eventTicketId;
    private final EventId eventId;
    private final CustomerId customerId;
    private final int ordering;

    public EventTicket(final EventTicketId eventTicketId, final EventId eventId, final CustomerId customerId, final int ordering) {
        this.eventTicketId = eventTicketId;
        this.eventId = eventId;
        this.customerId = customerId;
        this.ordering = ordering;
    }

    public static EventTicket newTicket(final EventId eventId, final CustomerId customerId, final int ordering) {
        return new EventTicket(EventTicketId.unique(), eventId, customerId, ordering);
    }

    public EventTicketId eventTicketId() { return eventTicketId; }
    public EventId eventId() { return eventId; }
    public CustomerId customerId() { return customerId; }
    public int ordering() { return ordering; }
}
