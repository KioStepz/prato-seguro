package br.com.pratoseguro.domain;

import java.util.List;

/**
 * Restaurante que atende ao perfil, com a contagem de pratos seguros e em atenção.
 *
 * @param distanceKm distância até o ponto de origem da busca, ou nula se não houver origem ou localização
 */
public record RestaurantMatch(Restaurant restaurant, List<DishResult> dishes, long safeCount, long cautionCount,
                              Double distanceKm) {

    public RestaurantMatch {
        dishes = List.copyOf(dishes);
    }

    public RestaurantMatch(Restaurant restaurant, List<DishResult> dishes, long safeCount, long cautionCount) {
        this(restaurant, dishes, safeCount, cautionCount, null);
    }
}
