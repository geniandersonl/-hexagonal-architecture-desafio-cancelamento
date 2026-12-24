package br.com.fullcycle.hexagonal.infrastructure.repositories;

import br.com.fullcycle.hexagonal.application.domain.customer.Customer;
import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import br.com.fullcycle.hexagonal.application.domain.person.Cpf;
import br.com.fullcycle.hexagonal.application.domain.person.Email;
import br.com.fullcycle.hexagonal.application.repositories.CustomerRepository;
import br.com.fullcycle.hexagonal.infrastructure.jpa.entities.CustomerEntity;
import br.com.fullcycle.hexagonal.infrastructure.jpa.repositories.CustomerJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CustomerDatabaseRepository implements CustomerRepository {
    private final CustomerJpaRepository customerJpaRepository;

    public CustomerDatabaseRepository(final CustomerJpaRepository customerJpaRepository) {
        this.customerJpaRepository = customerJpaRepository;
    }

    @Override public Optional<Customer> customerOfId(CustomerId anId) { return customerJpaRepository.findById(UUID.fromString(anId.value())).map(CustomerEntity::toCustomer); }
    @Override public Optional<Customer> customerOfCPF(Cpf cpf) { return customerJpaRepository.findByCpf(cpf.value()).map(CustomerEntity::toCustomer); }
    @Override public Optional<Customer> customerOfEmail(Email email) { return customerJpaRepository.findByEmail(email.value()).map(CustomerEntity::toCustomer); }
    @Override public Customer create(Customer customer) { return customerJpaRepository.save(CustomerEntity.of(customer)).toCustomer(); }
    @Override public Customer update(Customer customer) { return customerJpaRepository.save(CustomerEntity.of(customer)).toCustomer(); }
    @Override public void deleteAll() { customerJpaRepository.deleteAll(); }
}
