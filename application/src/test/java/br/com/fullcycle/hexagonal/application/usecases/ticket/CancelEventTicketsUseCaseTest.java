package br.com.fullcycle.hexagonal.application.usecases.ticket;

import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.TicketStatus;
import br.com.fullcycle.hexagonal.application.repository.InMemoryTicketRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CancelEventTicketsUseCaseTest {

    @Test
    @DisplayName("Deve cancelar todos os ingressos de um evento de forma idempotente")
    public void testCancelEventTickets() {
        final var ticketRepository = new InMemoryTicketRepository();
        final var eventId = EventId.unique();
        final var otherEventId = EventId.unique();

        final var ticket1 = ticketRepository.create(Ticket.newTicket(CustomerId.unique(), eventId));
        final var ticket2 = ticketRepository.create(Ticket.newTicket(CustomerId.unique(), eventId));
        final var otherTicket = ticketRepository.create(Ticket.newTicket(CustomerId.unique(), otherEventId));

        final var useCase = new CancelEventTicketsUseCase(ticketRepository);

        final var output = useCase.execute(new CancelEventTicketsUseCase.Input(eventId.value()));
        Assertions.assertEquals(eventId.value(), output.eventId());
        Assertions.assertEquals(2, output.cancelledCount());
        Assertions.assertEquals(TicketStatus.CANCELLED, ticketRepository.ticketOfId(ticket1.ticketId()).get().status());
        Assertions.assertEquals(TicketStatus.CANCELLED, ticketRepository.ticketOfId(ticket2.ticketId()).get().status());
        Assertions.assertEquals(TicketStatus.PENDING, ticketRepository.ticketOfId(otherTicket.ticketId()).get().status());

        // Reprocessamento idempotente
        Assertions.assertDoesNotThrow(() -> useCase.execute(new CancelEventTicketsUseCase.Input(eventId.value())));
        Assertions.assertEquals(TicketStatus.CANCELLED, ticketRepository.ticketOfId(ticket1.ticketId()).get().status());
    }
}
