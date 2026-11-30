package br.com.pratoseguro.domain;

import java.util.List;

/** Restaurante cadastrado com seu cardápio. */
public record Restaurant(String id, String name, String neighborhood, String city, List<Dish> dishes) {
    public Restaurant {
        dishes = List.copyOf(dishes);
    }
}
