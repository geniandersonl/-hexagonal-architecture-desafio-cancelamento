package br.com.fullcycle.hexagonal.infrastructure.gateways;

import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.event.EventCancelled;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.TicketStatus;
import br.com.fullcycle.hexagonal.application.repositories.TicketRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class EventCancellationEndToEndTest {

    @Autowired
    private ConsumerQueueGateway consumerQueueGateway;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private ObjectMapper mapper;

    @Test
    @DisplayName("Deve cancelar todos os ingressos do evento ao consumir EventCancelled pelo ConsumerQueueGateway")
    public void testAsyncTicketCancellationFlow() throws Exception {
        final var eventId = EventId.unique();
        final var ticket1 = this.ticketRepository.create(Ticket.newTicket(CustomerId.unique(), eventId));
        final var ticket2 = this.ticketRepository.create(Ticket.newTicket(CustomerId.unique(), eventId));

        final var domainEvent = new EventCancelled(eventId.value());
        final var json = this.mapper.writeValueAsString(domainEvent);

        this.consumerQueueGateway.consume(json);

        final var tickets = this.ticketRepository.ticketsByEventId(eventId);
        Assertions.assertEquals(2, tickets.size());
        Assertions.assertTrue(tickets.stream().allMatch(t -> t.status() == TicketStatus.CANCELLED));
        Assertions.assertEquals(TicketStatus.CANCELLED, this.ticketRepository.ticketOfId(ticket1.ticketId()).get().status());
        Assertions.assertEquals(TicketStatus.CANCELLED, this.ticketRepository.ticketOfId(ticket2.ticketId()).get().status());
    }
}
