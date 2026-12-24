package br.com.fullcycle.hexagonal.application.repository;

import br.com.fullcycle.hexagonal.application.domain.event.Event;
import br.com.fullcycle.hexagonal.application.domain.event.EventId;
import br.com.fullcycle.hexagonal.application.repositories.EventRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryEventRepository implements EventRepository {
    private final Map<String, Event> events = new HashMap<>();

    @Override
    public Optional<Event> eventOfId(final EventId anId) {
        return Optional.ofNullable(events.get(anId.value()));
    }

    @Override
    public Event create(final Event anEvent) {
        events.put(anEvent.eventId().value(), anEvent);
        return anEvent;
    }

    @Override
    public Event update(final Event anEvent) {
        events.put(anEvent.eventId().value(), anEvent);
        return anEvent;
    }

    @Override
    public void deleteAll() {
        events.clear();
    }
}
