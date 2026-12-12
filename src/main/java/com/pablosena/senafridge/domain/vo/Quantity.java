package com.pablosena.senafridge.domain.vo;

import com.pablosena.senafridge.domain.exception.DomainValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record Quantity(
        @Column(name = "quantity", nullable = false)
        Integer value
) {
    public Quantity {
        validate(value);
    }

    public static Quantity of(int value) {
        return new Quantity(value);
    }

    public Quantity add(Integer amount) {
        validate(amount);
        try {
            return new Quantity(Math.addExact(this.value, amount));
        } catch (ArithmeticException e) {
            throw new DomainValidationException("A quantidade total excede o limite máximo permitido.");
        }
    }

    public Quantity subtract(Integer amount) {
        validate(amount);

        if (amount >= this.value) {
            throw new DomainValidationException(
                    "A quantidade a ser removida deve ser menor que a quantidade atual em estoque."
            );
        }

        return new Quantity(this.value - amount);
    }

    private static void validate(Integer value) {
        if (value == null) {
            throw new DomainValidationException("A quantidade não pode ser nula.");
        }

        if (value <= 0) {
            throw new DomainValidationException("A quantidade deve ser maior que zero.");
        }
    }
}