package br.com.fullcycle.hexagonal.infrastructure.jpa.entities;

import br.com.fullcycle.hexagonal.application.domain.DomainEvent;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;
import java.util.function.Function;

@Entity(name = "Outbox")
@Table(name = "outbox")
public class OutboxEntity {

    @Id
    private UUID id;

    private String type;

    @Column(columnDefinition = "TEXT")
    private String content;

    private boolean published;

    public OutboxEntity() {}

    public OutboxEntity(final UUID id, final String type, final String content, final boolean published) {
        this.id = id;
        this.type = type;
        this.content = content;
        this.published = published;
    }

    public static OutboxEntity of(final DomainEvent event, final Function<Object, String> converter) {
        return new OutboxEntity(UUID.fromString(event.domainEventId()), event.type(), converter.apply(event), false);
    }

    public UUID getId() { return id; }
    public String getType() { return type; }
    public String getContent() { return content; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
}
