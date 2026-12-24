package br.com.fullcycle.hexagonal.application.usecases.event;

import br.com.fullcycle.hexagonal.application.UseCase;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;
import br.com.fullcycle.hexagonal.application.repositories.EventRepository;

import java.util.Objects;

public class CancelEventUseCase extends UseCase<CancelEventUseCase.Input, CancelEventUseCase.Output> {

    private final EventRepository eventRepository;

    public CancelEventUseCase(final EventRepository eventRepository) {
        this.eventRepository = Objects.requireNonNull(eventRepository);
    }

    @Override
    public Output execute(final Input input) {
        final var anEvent = this.eventRepository.eventOfId(EventId.with(input.eventId()))
                .orElseThrow(() -> new ValidationException("Event not found"));

        anEvent.cancel();
        this.eventRepository.update(anEvent);

        return new Output(anEvent.eventId().value(), anEvent.status().name());
    }

    public record Input(String eventId) {
    }

    public record Output(String id, String status) {
    }
}
