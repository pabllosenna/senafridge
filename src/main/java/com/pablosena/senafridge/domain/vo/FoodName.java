package com.pablosena.senafridge.domain.vo;

import com.pablosena.senafridge.domain.exception.DomainValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record FoodName(
        @Column(name = "name", nullable = false, length = 100)
        String value
) {
    private static final int MIN_LENGTH = 2;
    private static final int MAX_LENGTH = 100;

    public FoodName {
        value = normalizeAndValidate(value);
    }

    private static String normalizeAndValidate(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException("O nome do alimento não pode ser nulo ou vazio.");
        }

        String normalized = value.strip();

        if (normalized.length() < MIN_LENGTH) {
            throw new DomainValidationException("O nome do alimento deve ter pelo menos " + MIN_LENGTH + " caracteres.");
        }

        if (normalized.length() > MAX_LENGTH) {
            throw new DomainValidationException("O nome do alimento deve ter no máximo " + MAX_LENGTH + " caracteres.");
        }

        return normalized;
    }
}
