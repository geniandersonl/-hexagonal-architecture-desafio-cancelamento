package br.com.fullcycle.hexagonal.infrastructure.jpa.entities;

import br.com.fullcycle.hexagonal.application.domain.partner.Partner;
import br.com.fullcycle.hexagonal.application.domain.partner.PartnerId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity(name = "Partner")
@Table(name = "partners")
public class PartnerEntity {
    @Id
    private UUID id;
    private String name;
    private String cnpj;
    private String email;

    public PartnerEntity() {}

    public PartnerEntity(final UUID id, final String name, final String cnpj, final String email) {
        this.id = id;
        this.name = name;
        this.cnpj = cnpj;
        this.email = email;
    }

    public static PartnerEntity of(final Partner p) {
        return new PartnerEntity(UUID.fromString(p.partnerId().value()), p.name().value(), p.cnpj().value(), p.email().value());
    }

    public Partner toPartner() {
        return new Partner(PartnerId.with(id.toString()), name, cnpj, email);
    }
}
