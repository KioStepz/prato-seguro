package br.com.pratoseguro.domain;

import java.util.List;

/** Restaurante que atende ao perfil, com a contagem de pratos seguros e em atenção. */
public record RestaurantMatch(Restaurant restaurant, List<DishResult> dishes, long safeCount, long cautionCount) {
    public RestaurantMatch {
        dishes = List.copyOf(dishes);
    }
}
