package br.com.fullcycle.hexagonal.infrastructure.rest.presenters;

import br.com.fullcycle.hexagonal.application.Presenter;
import br.com.fullcycle.hexagonal.application.usecases.event.GetEventByIdUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GetEventByIdResponseEntity implements Presenter<Optional<GetEventByIdUseCase.Output>, Object> {

    @Override
    public ResponseEntity<Object> present(final Optional<GetEventByIdUseCase.Output> output) {
        return output.map(ResponseEntity::<Object>ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Object> present(final Throwable error) {
        return ResponseEntity.notFound().build();
    }
}
