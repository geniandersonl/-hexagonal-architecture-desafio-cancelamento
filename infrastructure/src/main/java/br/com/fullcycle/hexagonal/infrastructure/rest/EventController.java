package br.com.fullcycle.hexagonal.infrastructure.rest;

import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;
import br.com.fullcycle.hexagonal.application.usecases.event.CancelEventUseCase;
import br.com.fullcycle.hexagonal.application.usecases.event.CreateEventUseCase;
import br.com.fullcycle.hexagonal.application.usecases.event.GetEventByIdUseCase;
import br.com.fullcycle.hexagonal.application.usecases.event.SubscribeCustomerToEventUseCase;
import br.com.fullcycle.hexagonal.infrastructure.dtos.NewEventDTO;
import br.com.fullcycle.hexagonal.infrastructure.dtos.SubscribeDTO;
import br.com.fullcycle.hexagonal.infrastructure.rest.presenters.GetEventByIdResponseEntity;
import br.com.fullcycle.hexagonal.infrastructure.rest.presenters.PublicGetEventByIdResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.Objects;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping(value = "events")
public class EventController {

    private final CreateEventUseCase createEventUseCase;
    private final SubscribeCustomerToEventUseCase subscribeCustomerToEventUseCase;
    private final CancelEventUseCase cancelEventUseCase;
    private final GetEventByIdUseCase getEventByIdUseCase;
    private final GetEventByIdResponseEntity getEventByIdPresenter;
    private final PublicGetEventByIdResponseEntity publicGetEventByIdPresenter;

    public EventController(
            final CreateEventUseCase createEventUseCase,
            final SubscribeCustomerToEventUseCase subscribeCustomerToEventUseCase,
            final CancelEventUseCase cancelEventUseCase,
            final GetEventByIdUseCase getEventByIdUseCase,
            final GetEventByIdResponseEntity getEventByIdPresenter,
            final PublicGetEventByIdResponseEntity publicGetEventByIdPresenter
    ) {
        this.createEventUseCase = Objects.requireNonNull(createEventUseCase);
        this.subscribeCustomerToEventUseCase = Objects.requireNonNull(subscribeCustomerToEventUseCase);
        this.cancelEventUseCase = Objects.requireNonNull(cancelEventUseCase);
        this.getEventByIdUseCase = Objects.requireNonNull(getEventByIdUseCase);
        this.getEventByIdPresenter = Objects.requireNonNull(getEventByIdPresenter);
        this.publicGetEventByIdPresenter = Objects.requireNonNull(publicGetEventByIdPresenter);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public ResponseEntity<?> create(@RequestBody final NewEventDTO dto) {
        try {
            final var output = createEventUseCase.execute(
                    new CreateEventUseCase.Input(dto.date(), dto.name(), dto.partnerId(), dto.totalSpots())
            );
            return ResponseEntity.created(URI.create("/events/" + output.id())).body(output);
        } catch (final ValidationException ex) {
            return ResponseEntity.unprocessableEntity().body(ex.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(
            @PathVariable final String id,
            @RequestHeader(name = "X-Public", required = false) final String xPublic
    ) {
        final var presenter = xPublic != null ? this.publicGetEventByIdPresenter : this.getEventByIdPresenter;
        return (ResponseEntity<?>) this.getEventByIdUseCase.execute(new GetEventByIdUseCase.Input(id), presenter);
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable final String id) {
        try {
            final var output = this.cancelEventUseCase.execute(new CancelEventUseCase.Input(id));
            return ResponseEntity.ok(output);
        } catch (final ValidationException ex) {
            return ResponseEntity.unprocessableEntity().body(ex.getMessage());
        }
    }

    @Transactional
    @PostMapping(value = "/{id}/subscribe")
    public ResponseEntity<?> subscribe(@PathVariable final String id, @RequestBody final SubscribeDTO dto) {
        try {
            final var output = subscribeCustomerToEventUseCase.execute(
                    new SubscribeCustomerToEventUseCase.Input(dto.customerId(), id)
            );
            return ResponseEntity.ok(output);
        } catch (final ValidationException ex) {
            return ResponseEntity.unprocessableEntity().body(ex.getMessage());
        }
    }
}
