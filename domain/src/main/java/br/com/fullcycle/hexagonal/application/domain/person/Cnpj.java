package br.com.fullcycle.hexagonal.application.domain.person;

import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;

public record Cnpj(String value) {
    public Cnpj {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Invalid value for Cnpj");
        }
    }
}
