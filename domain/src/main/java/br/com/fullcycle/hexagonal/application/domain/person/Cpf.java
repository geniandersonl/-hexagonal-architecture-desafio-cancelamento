package br.com.fullcycle.hexagonal.application.domain.person;

import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;

public record Cpf(String value) {
    public Cpf {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Invalid value for Cpf");
        }
    }
}
