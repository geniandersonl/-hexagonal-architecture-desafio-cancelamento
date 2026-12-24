package br.com.fullcycle.hexagonal.application.usecases.event;

import br.com.fullcycle.hexagonal.application.UseCase;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.repositories.EventRepository;

import java.util.Objects;
import java.util.Optional;

public class GetEventByIdUseCase extends UseCase<GetEventByIdUseCase.Input, Optional<GetEventByIdUseCase.Output>> {

    private final EventRepository eventRepository;

    public GetEventByIdUseCase(final EventRepository eventRepository) {
        this.eventRepository = Objects.requireNonNull(eventRepository);
    }

    @Override
    public Optional<Output> execute(final Input input) {
        return this.eventRepository.eventOfId(EventId.with(input.id()))
                .map(event -> new Output(
                        event.eventId().value(),
                        event.name().value(),
                        event.date().toString(),
                        event.totalSpots(),
                        event.status().name()
                ));
    }

    public record Input(String id) {
    }

    public record Output(
            String id,
            String name,
            String date,
            int totalSpots,
            String status
    ) {
    }
}
