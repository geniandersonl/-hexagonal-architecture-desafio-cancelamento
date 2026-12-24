package br.com.fullcycle.hexagonal.infrastructure.gateways;

import br.com.fullcycle.hexagonal.application.domain.event.EventCancelled;
import br.com.fullcycle.hexagonal.application.domain.event.EventTicketReserved;
import br.com.fullcycle.hexagonal.application.usecases.ticket.CancelEventTicketsUseCase;
import br.com.fullcycle.hexagonal.application.usecases.ticket.CreateTicketForCustomerUseCase;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ConsumerQueueGateway {

    private final CreateTicketForCustomerUseCase createTicketForCustomerUseCase;
    private final CancelEventTicketsUseCase cancelEventTicketsUseCase;
    private final ObjectMapper mapper;

    public ConsumerQueueGateway(
            final CreateTicketForCustomerUseCase createTicketForCustomerUseCase,
            final CancelEventTicketsUseCase cancelEventTicketsUseCase,
            final ObjectMapper mapper
    ) {
        this.createTicketForCustomerUseCase = Objects.requireNonNull(createTicketForCustomerUseCase);
        this.cancelEventTicketsUseCase = Objects.requireNonNull(cancelEventTicketsUseCase);
        this.mapper = Objects.requireNonNull(mapper);
    }

    public void consume(final String content) {
        if (content == null) {
            return;
        }
        try {
            if (content.contains(EventCancelled.EVENT_TYPE)) {
                final var event = this.mapper.readValue(content, EventCancelled.class);
                this.cancelEventTicketsUseCase.execute(new CancelEventTicketsUseCase.Input(event.eventId()));
            } else if (content.contains("event-ticket.reserved")) {
                final var event = this.mapper.readValue(content, EventTicketReserved.class);
                this.createTicketForCustomerUseCase.execute(
                        new CreateTicketForCustomerUseCase.Input(
                                event.eventTicketId(),
                                event.eventId(),
                                event.customerId()
                        )
                );
            }
        } catch (final Exception ex) {
            throw new RuntimeException("Error processing domain event from queue", ex);
        }
    }
}
