package br.com.fullcycle.hexagonal.application.usecases.ticket;

import br.com.fullcycle.hexagonal.application.UseCase;
import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.event.ticket.Ticket;
import br.com.fullcycle.hexagonal.application.repositories.TicketRepository;

import java.util.Objects;

public class CreateTicketForCustomerUseCase extends UseCase<CreateTicketForCustomerUseCase.Input, CreateTicketForCustomerUseCase.Output> {
    private final TicketRepository ticketRepository;

    public CreateTicketForCustomerUseCase(final TicketRepository ticketRepository) {
        this.ticketRepository = Objects.requireNonNull(ticketRepository);
    }

    @Override
    public Output execute(final Input input) {
        final var ticket = ticketRepository.create(Ticket.newTicket(CustomerId.with(input.customerId()), EventId.with(input.eventId())));
        return new Output(ticket.ticketId().value(), ticket.eventId().value(), ticket.customerId().value(), ticket.status().name());
    }

    public record Input(String eventTicketId, String eventId, String customerId) {}
    public record Output(String id, String eventId, String customerId, String status) {}
}
