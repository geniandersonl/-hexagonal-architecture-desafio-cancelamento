package br.com.fullcycle.hexagonal.application.domain.event.ticket;

import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;

import java.util.UUID;

public record TicketId(String value) {
    public TicketId {
        if (value == null) {
            throw new ValidationException("Invalid value for TicketId");
        }
    }

    public static TicketId unique() {
        return new TicketId(UUID.randomUUID().toString());
    }

    public static TicketId with(final String value) {
        return new TicketId(UUID.fromString(value).toString());
    }
}
