package com.pablosena.senafridge.domain.vo;

import com.pablosena.senafridge.domain.exception.DomainValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigInteger;

@Embeddable
public record Quantity(@Column(name = "quantity", nullable = false) BigInteger value) {
    public Quantity {
        validate(value);
    }

    public Quantity add(BigInteger amount) {
        validate(value);
        return new Quantity(this.value.add(amount));
    }

    public Quantity subtract(BigInteger amount) {
        validate(amount);

        if (amount.compareTo(this.value) >= 0) {
            throw new DomainValidationException("A quantidade a ser removida deve ser menor que a quantidade atual em estoque.");
        }

        return new Quantity(this.value.subtract(amount));
    }

    private static void validate(BigInteger value) {
        if (value == null) {
            throw new DomainValidationException("A quantidade não pode ser nula.");
        }

        if (value.compareTo(BigInteger.ZERO) <= 0) {
            throw new DomainValidationException("A quantidade deve ser maior que zero.");
        }
    }
}
