package com.pablosena.senafridge.domain.vo;

import com.pablosena.senafridge.domain.exception.DomainValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Embeddable
public record ExpirationDate(
        @Column(name = "expiration_date", nullable = false)
        LocalDate value
) {
    public ExpirationDate {
        validate(value);
    }

    public boolean isExpired() {
        return isExpired(LocalDate.now());
    }

    public boolean isExpired(LocalDate referenceDate) {
        if (referenceDate == null) {
            throw new DomainValidationException("A data de referência não pode ser nula.");
        }
        return referenceDate.isAfter(this.value);
    }

    public boolean isExpiringWithinDays(long days) {
        return isExpiringWithinDays(days, LocalDate.now());
    }

    public boolean isExpiringWithinDays(long days, LocalDate referenceDate) {
        if (days < 0) {
            throw new DomainValidationException("A quantidade de dias não pode ser negativa.");
        }
        return !isExpired(referenceDate) && ChronoUnit.DAYS.between(referenceDate, this.value) <= days;
    }

    private static void validate(LocalDate value) {
        if (value == null) {
            throw new DomainValidationException("A data de validade não pode ser nula.");
        }
    }
}