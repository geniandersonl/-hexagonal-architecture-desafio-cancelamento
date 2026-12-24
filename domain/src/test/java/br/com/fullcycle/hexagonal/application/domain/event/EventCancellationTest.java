package br.com.fullcycle.hexagonal.application.domain.event;

import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.TicketStatus;
import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;
import br.com.fullcycle.hexagonal.application.domain.partner.Partner;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class EventCancellationTest {

    @Test
    @DisplayName("Deve cancelar um evento ativo e registrar EventCancelled")
    public void testCancelActiveEvent() {
        final var aPartner = Partner.newPartner("John Doe", "41.536.538/0001-00", "john@doe.com");
        final var anEvent = Event.newEvent("Disney on Ice", "2021-01-01", 10, aPartner);

        anEvent.cancel();

        Assertions.assertEquals(EventStatus.CANCELLED, anEvent.status());
        Assertions.assertTrue(anEvent.allDomainEvents().stream()
                .anyMatch(e -> e instanceof EventCancelled ec
                        && ec.eventId().equals(anEvent.eventId().value())
                        && EventCancelled.EVENT_TYPE.equals(ec.type())));
    }

    @Test
    @DisplayName("Não deve permitir cancelar um evento já cancelado")
    public void testCancelAlreadyCancelledEvent() {
        final var aPartner = Partner.newPartner("John Doe", "41.536.538/0001-00", "john@doe.com");
        final var anEvent = Event.newEvent("Disney on Ice", "2021-01-01", 10, aPartner);
        anEvent.cancel();

        final var ex = Assertions.assertThrows(ValidationException.class, anEvent::cancel);
        Assertions.assertEquals("Event already cancelled", ex.getMessage());
    }

    @Test
    @DisplayName("Não deve permitir reservar lugar em evento cancelado")
    public void testReserveTicketInCancelledEvent() {
        final var aPartner = Partner.newPartner("John Doe", "41.536.538/0001-00", "john@doe.com");
        final var anEvent = Event.newEvent("Disney on Ice", "2021-01-01", 10, aPartner);
        anEvent.cancel();

        final var ex = Assertions.assertThrows(
                ValidationException.class,
                () -> anEvent.reserveTicket(CustomerId.unique())
        );
        Assertions.assertEquals("Event is cancelled", ex.getMessage());
    }

    @Test
    @DisplayName("Deve cancelar um ingresso de forma idempotente")
    public void testCancelTicketIdempotent() {
        final var aTicket = Ticket.newTicket(CustomerId.unique(), EventId.unique());

        aTicket.cancel();
        Assertions.assertEquals(TicketStatus.CANCELLED, aTicket.status());

        Assertions.assertDoesNotThrow(aTicket::cancel);
        Assertions.assertEquals(TicketStatus.CANCELLED, aTicket.status());
    }
}
