package com.pablosena.senafridge.web.dto;

import com.pablosena.senafridge.domain.model.Food;

import java.time.LocalDate;
import java.util.Objects;

public record FoodResponse(
        Long id,
        String name,
        Integer quantity,
        LocalDate expirationDate,
        boolean expired
) {
    public static FoodResponse from(Food food) {
        Objects.requireNonNull(food, "A entidade Food não pode ser nula para conversão em FoodResponse.");

        return new FoodResponse(
                food.getId(),
                food.getName().value(),
                food.getQuantity().value(),
                food.getExpirationDate().value(),
                food.isExpired()
        );
    }

}
