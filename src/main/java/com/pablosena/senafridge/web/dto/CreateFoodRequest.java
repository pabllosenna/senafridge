package com.pablosena.senafridge.web.dto;

import java.time.LocalDate;

public record CreateFoodRequest(
        String name,
        Integer quantity,
        LocalDate expirationDate
) {
}
