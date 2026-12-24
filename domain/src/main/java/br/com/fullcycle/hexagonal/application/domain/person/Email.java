package br.com.fullcycle.hexagonal.application.domain.person;

import br.com.fullcycle.hexagonal.application.domain.exceptions.ValidationException;

public record Email(String value) {
    public Email {
        if (value == null || !value.contains("@")) {
            throw new ValidationException("Invalid value for Email");
        }
    }
}
