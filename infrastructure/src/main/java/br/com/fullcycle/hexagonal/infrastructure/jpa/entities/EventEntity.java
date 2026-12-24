package br.com.fullcycle.hexagonal.infrastructure.jpa.entities;

import br.com.fullcycle.hexagonal.application.domain.event.Event;
import br.com.fullcycle.hexagonal.application.domain.event.EventStatus;
import br.com.fullcycle.hexagonal.application.domain.event.EventTicket;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity(name = "Event")
@Table(name = "events")
public class EventEntity {

    @Id
    private UUID id;

    private String name;

    private LocalDate date;

    private int totalSpots;

    private UUID partnerId;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "event")
    private Set<EventTicketEntity> tickets;

    public EventEntity() {
        this.tickets = new HashSet<>();
    }

    public EventEntity(
            final UUID id,
            final String name,
            final LocalDate date,
            final int totalSpots,
            final UUID partnerId,
            final EventStatus status,
            final Set<EventTicketEntity> tickets
    ) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.totalSpots = totalSpots;
        this.partnerId = partnerId;
        this.status = status != null ? status : EventStatus.ACTIVE;
        this.tickets = tickets != null ? tickets : new HashSet<>();
    }

    public static EventEntity of(final Event event) {
        final var entity = new EventEntity(
                UUID.fromString(event.eventId().value()),
                event.name().value(),
                event.date(),
                event.totalSpots(),
                UUID.fromString(event.partnerId().value()),
                event.status(),
                new HashSet<>()
        );
        event.allTickets().forEach(entity::addTicket);
        return entity;
    }

    public Event toEvent() {
        return Event.restore(
                this.getId().toString(),
                this.getName(),
                this.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE),
                this.getTotalSpots(),
                this.getPartnerId().toString(),
                this.getStatus(),
                this.getTickets().stream()
                        .map(EventTicketEntity::toEventTicket)
                        .collect(Collectors.toSet())
        );
    }

    private void addTicket(final EventTicket ticket) {
        this.tickets.add(EventTicketEntity.of(this, ticket));
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getTotalSpots() {
        return totalSpots;
    }

    public UUID getPartnerId() {
        return partnerId;
    }

    public EventStatus getStatus() {
        return status != null ? status : EventStatus.ACTIVE;
    }

    public void setStatus(final EventStatus status) {
        this.status = status;
    }

    public Set<EventTicketEntity> getTickets() {
        return tickets;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventEntity that = (EventEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
