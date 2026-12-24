package br.com.fullcycle.hexagonal.application.usecases.event;

import br.com.fullcycle.hexagonal.application.domain.event.Event;
import br.com.fullcycle.hexagonal.application.domain.event.EventCancelled;
import br.com.fullcycle.hexagonal.application.domain.event.EventStatus;
import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;
import br.com.fullcycle.hexagonal.application.domain.partner.Partner;
import br.com.fullcycle.hexagonal.application.repository.InMemoryEventRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class CancelEventUseCaseTest {

    @Test
    @DisplayName("Deve cancelar um evento existente e ativo")
    public void testCancelEvent() {
        final var eventRepository = new InMemoryEventRepository();
        final var partner = Partner.newPartner("John Doe", "41.536.538/0001-00", "john@doe.com");
        final var event = eventRepository.create(Event.newEvent("Disney on Ice", "2021-01-01", 10, partner));

        final var useCase = new CancelEventUseCase(eventRepository);
        final var output = useCase.execute(new CancelEventUseCase.Input(event.eventId().value()));

        Assertions.assertEquals(event.eventId().value(), output.id());
        Assertions.assertEquals(EventStatus.CANCELLED.name(), output.status());
        Assertions.assertTrue(event.allDomainEvents().stream().anyMatch(e -> e instanceof EventCancelled));
    }

    @Test
    @DisplayName("Não deve cancelar um evento inexistente")
    public void testCancelNonExistentEvent() {
        final var eventRepository = new InMemoryEventRepository();
        final var useCase = new CancelEventUseCase(eventRepository);

        final var ex = Assertions.assertThrows(
                ValidationException.class,
                () -> useCase.execute(new CancelEventUseCase.Input("00000000-0000-0000-0000-000000000000"))
        );
        Assertions.assertEquals("Event not found", ex.getMessage());
    }

    @Test
    @DisplayName("Não deve cancelar um evento já cancelado")
    public void testCancelAlreadyCancelledEvent() {
        final var eventRepository = new InMemoryEventRepository();
        final var partner = Partner.newPartner("John Doe", "41.536.538/0001-00", "john@doe.com");
        final var event = Event.newEvent("Disney on Ice", "2021-01-01", 10, partner);
        event.cancel();
        eventRepository.create(event);

        final var useCase = new CancelEventUseCase(eventRepository);

        final var ex = Assertions.assertThrows(
                ValidationException.class,
                () -> useCase.execute(new CancelEventUseCase.Input(event.eventId().value()))
        );
        Assertions.assertEquals("Event already cancelled", ex.getMessage());
    }
}
