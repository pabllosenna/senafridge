package com.pablosena.senafridge.domain.model;

import com.pablosena.senafridge.domain.exception.DomainValidationException;
import com.pablosena.senafridge.domain.vo.ExpirationDate;
import com.pablosena.senafridge.domain.vo.FoodName;
import com.pablosena.senafridge.domain.vo.Quantity;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "foods")
public class Food {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private FoodName name;

    @Embedded
    private Quantity quantity;

    @Embedded
    private ExpirationDate expirationDate;

    protected Food() {}

    private Food(FoodName name, Quantity quantity, ExpirationDate expirationDate) {
        this.name = name;
        this.quantity = quantity;
        this.expirationDate = expirationDate;
    }

    public static Food create(FoodName name, Quantity quantity, ExpirationDate expirationDate) {
        if (name == null) {
            throw new DomainValidationException("O nome do alimento é obrigatório.");
        }
        if (quantity == null) {
            throw new DomainValidationException("A quantidade do alimento é obrigatória.");
        }
        if (expirationDate == null) {
            throw new DomainValidationException("A data de validade é obrigatória.");
        }
        if (expirationDate.isExpired()) {
            throw new DomainValidationException("Não é permitido cadastrar um alimento já vencido.");
        }

        return new Food(name, quantity, expirationDate);
    }

    public void rename(FoodName newName) {
        if (newName == null) {
            throw new DomainValidationException("O novo nome do alimento não pode ser nulo.");
        }
        this.name = newName;
    }

    public void addQuantity(Integer amount) {
        this.quantity = this.quantity.add(amount);
    }

    public void consume(Integer amount) {
        this.quantity = this.quantity.subtract(amount);
    }

    public boolean isExpired() {
        return this.expirationDate.isExpired();
    }

    public boolean isExpiringWithinDays(long days) {
        return this.expirationDate.isExpiringWithinDays(days);
    }

    public Long getId() {
        return id;
    }

    public FoodName getName() {
        return name;
    }

    public Quantity getQuantity() {
        return quantity;
    }

    public ExpirationDate getExpirationDate() {
        return expirationDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Food other)) return false;
        return this.id != null && Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Food.class.hashCode();
    }
}
