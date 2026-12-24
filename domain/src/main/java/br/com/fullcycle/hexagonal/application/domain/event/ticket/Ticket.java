package br.com.fullcycle.hexagonal.application.domain.event.ticket;

import br.com.fullcycle.hexagonal.application.domain.DomainEvent;
import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Ticket {

    private final TicketId ticketId;
    private final CustomerId customerId;
    private final EventId eventId;
    private TicketStatus status;
    private Instant paidAt;
    private Instant reservedAt;
    private final Set<DomainEvent> domainEvents;

    public Ticket(
            final TicketId ticketId,
            final CustomerId customerId,
            final EventId eventId,
            final TicketStatus status,
            final Instant paidAt,
            final Instant reservedAt
    ) {
        this.ticketId = ticketId;
        this.customerId = customerId;
        this.eventId = eventId;
        this.status = status;
        this.paidAt = paidAt;
        this.reservedAt = reservedAt;
        this.domainEvents = new HashSet<>();
    }

    public static Ticket newTicket(final CustomerId customerId, final EventId eventId) {
        if (customerId == null) {
            throw new ValidationException("Invalid customerId for Ticket");
        }
        if (eventId == null) {
            throw new ValidationException("Invalid eventId for Ticket");
        }
        final var aTicket = new Ticket(
                TicketId.unique(),
                customerId,
                eventId,
                TicketStatus.PENDING,
                null,
                Instant.now()
        );
        aTicket.registerEvent(new TicketCreated(aTicket.ticketId.value(), eventId.value(), customerId.value()));
        return aTicket;
    }

    public void cancel() {
        if (this.status == TicketStatus.CANCELLED) {
            return; // Idempotente: cancelar um ingresso já cancelado não quebra o fluxo
        }
        this.status = TicketStatus.CANCELLED;
    }

    private void registerEvent(final DomainEvent event) {
        this.domainEvents.add(event);
    }

    public Set<DomainEvent> allDomainEvents() {
        return Collections.unmodifiableSet(this.domainEvents);
    }

    public TicketId ticketId() {
        return ticketId;
    }

    public CustomerId customerId() {
        return customerId;
    }

    public EventId eventId() {
        return eventId;
    }

    public TicketStatus status() {
        return status;
    }

    public Instant paidAt() {
        return paidAt;
    }

    public Instant reservedAt() {
        return reservedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ticket ticket = (Ticket) o;
        return Objects.equals(ticketId, ticket.ticketId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }
}
