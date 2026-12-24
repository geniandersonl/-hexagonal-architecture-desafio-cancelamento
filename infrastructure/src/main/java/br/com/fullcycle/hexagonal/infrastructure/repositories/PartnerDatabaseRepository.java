package br.com.fullcycle.hexagonal.infrastructure.repositories;

import br.com.fullcycle.hexagonal.application.domain.partner.Partner;
import br.com.fullcycle.hexagonal.application.domain.partner.PartnerId;
import br.com.fullcycle.hexagonal.application.domain.person.Cnpj;
import br.com.fullcycle.hexagonal.application.domain.person.Email;
import br.com.fullcycle.hexagonal.application.repositories.PartnerRepository;
import br.com.fullcycle.hexagonal.infrastructure.jpa.entities.PartnerEntity;
import br.com.fullcycle.hexagonal.infrastructure.jpa.repositories.PartnerJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class PartnerDatabaseRepository implements PartnerRepository {
    private final PartnerJpaRepository partnerJpaRepository;

    public PartnerDatabaseRepository(final PartnerJpaRepository partnerJpaRepository) {
        this.partnerJpaRepository = partnerJpaRepository;
    }

    @Override public Optional<Partner> partnerOfId(PartnerId anId) { return partnerJpaRepository.findById(UUID.fromString(anId.value())).map(PartnerEntity::toPartner); }
    @Override public Optional<Partner> partnerOfCNPJ(Cnpj cnpj) { return partnerJpaRepository.findByCnpj(cnpj.value()).map(PartnerEntity::toPartner); }
    @Override public Optional<Partner> partnerOfEmail(Email email) { return partnerJpaRepository.findByEmail(email.value()).map(PartnerEntity::toPartner); }
    @Override public Partner create(Partner partner) { return partnerJpaRepository.save(PartnerEntity.of(partner)).toPartner(); }
    @Override public Partner update(Partner partner) { return partnerJpaRepository.save(PartnerEntity.of(partner)).toPartner(); }
    @Override public void deleteAll() { partnerJpaRepository.deleteAll(); }
}
