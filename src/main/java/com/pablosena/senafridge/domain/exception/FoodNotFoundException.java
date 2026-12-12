package com.pablosena.senafridge.domain.exception;

public class FoodNotFoundException extends RuntimeException {
    public FoodNotFoundException(Long id) {
        super("Alimento não encontrado com o ID: " + id + ".");
    }

    public FoodNotFoundException(String message) {
        super(message);
    }
}