package br.com.fullcycle.hexagonal.application.domain.event;

import br.com.fullcycle.hexagonal.application.domain.DomainEvent;
import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;
import br.com.fullcycle.hexagonal.application.domain.partner.Partner;
import br.com.fullcycle.hexagonal.application.domain.partner.PartnerId;
import br.com.fullcycle.hexagonal.application.domain.person.Name;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Event {

    private final EventId eventId;
    private Name name;
    private LocalDate date;
    private int totalSpots;
    private PartnerId partnerId;
    private EventStatus status;
    private final Set<EventTicket> tickets;
    private final Set<DomainEvent> domainEvents;

    public Event(
            final EventId eventId,
            final String name,
            final String date,
            final Integer totalSpots,
            final PartnerId partnerId,
            final EventStatus status,
            final Set<EventTicket> tickets
    ) {
        this.eventId = eventId;
        this.setName(name);
        this.setDate(date);
        this.setTotalSpots(totalSpots);
        this.setPartnerId(partnerId);
        this.status = status != null ? status : EventStatus.ACTIVE;
        this.tickets = tickets != null ? tickets : new HashSet<>();
        this.domainEvents = new HashSet<>();
    }

    public static Event newEvent(
            final String name,
            final String date,
            final Integer totalSpots,
            final Partner partner
    ) {
        return new Event(
                EventId.unique(),
                name,
                date,
                totalSpots,
                partner.partnerId(),
                EventStatus.ACTIVE,
                new HashSet<>()
        );
    }

    public static Event restore(
            final String id,
            final String name,
            final String date,
            final int totalSpots,
            final String partnerId,
            final EventStatus status,
            final Set<EventTicket> tickets
    ) {
        return new Event(
                EventId.with(id),
                name,
                date,
                totalSpots,
                PartnerId.with(partnerId),
                status != null ? status : EventStatus.ACTIVE,
                tickets
        );
    }

    public EventTicket reserveTicket(final CustomerId aCustomerId) {
        if (this.status == EventStatus.CANCELLED) {
            throw new ValidationException("Event is cancelled");
        }

        this.allTickets().stream()
                .filter(it -> Objects.equals(it.customerId(), aCustomerId))
                .findFirst()
                .ifPresent(it -> {
                    throw new ValidationException("Email already registered");
                });

        if (totalSpots < allTickets().size() + 1) {
            throw new ValidationException("Event sold out");
        }

        final var newTicket = EventTicket.newTicket(this.eventId, aCustomerId, this.allTickets().size() + 1);
        this.tickets.add(newTicket);
        this.registerEvent(new EventTicketReserved(
                newTicket.eventTicketId().value(),
                this.eventId.value(),
                aCustomerId.value()
        ));
        return newTicket;
    }

    public void cancel() {
        if (this.status == EventStatus.CANCELLED) {
            throw new ValidationException("Event already cancelled");
        }
        this.status = EventStatus.CANCELLED;
        this.registerEvent(new EventCancelled(this.eventId.value()));
    }

    private void registerEvent(final DomainEvent event) {
        this.domainEvents.add(event);
    }

    public Set<DomainEvent> allDomainEvents() {
        return Collections.unmodifiableSet(this.domainEvents);
    }

    public EventId eventId() {
        return eventId;
    }

    public Name name() {
        return name;
    }

    public LocalDate date() {
        return date;
    }

    public int totalSpots() {
        return totalSpots;
    }

    public PartnerId partnerId() {
        return partnerId;
    }

    public EventStatus status() {
        return status;
    }

    public Set<EventTicket> allTickets() {
        return Collections.unmodifiableSet(tickets);
    }

    private void setName(final String name) {
        this.name = new Name(name);
    }

    private void setDate(final String date) {
        if (date == null) {
            throw new ValidationException("Invalid date for Event");
        }
        try {
            this.date = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (RuntimeException ex) {
            throw new ValidationException("Invalid date for Event", ex);
        }
    }

    private void setTotalSpots(final Integer totalSpots) {
        if (totalSpots == null) {
            throw new ValidationException("Invalid totalSpots for Event");
        }
        this.totalSpots = totalSpots;
    }

    private void setPartnerId(final PartnerId partnerId) {
        if (partnerId == null) {
            throw new ValidationException("Invalid partnerId for Event");
        }
        this.partnerId = partnerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(eventId, event.eventId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventId);
    }
}
