package br.com.fullcycle.hexagonal.infrastructure.jpa.entities;

import br.com.fullcycle.hexagonal.application.domain.customer.Customer;
import br.com.fullcycle.hexagonal.application.domain.customer.CustomerId;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity(name = "Customer")
@Table(name = "customers")
public class CustomerEntity {
    @Id
    private UUID id;
    private String name;
    private String cpf;
    private String email;

    public CustomerEntity() {}

    public CustomerEntity(final UUID id, final String name, final String cpf, final String email) {
        this.id = id;
        this.name = name;
        this.cpf = cpf;
        this.email = email;
    }

    public static CustomerEntity of(final Customer c) {
        return new CustomerEntity(UUID.fromString(c.customerId().value()), c.name().value(), c.cpf().value(), c.email().value());
    }

    public Customer toCustomer() {
        return new Customer(CustomerId.with(id.toString()), name, cpf, email);
    }
}
