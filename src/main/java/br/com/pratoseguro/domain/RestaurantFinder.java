package br.com.pratoseguro.domain;

import java.util.List;

/** Busca restaurantes com pratos seguros para o perfil. */
public class RestaurantFinder {

    private final SafetyEvaluator evaluator;

    public RestaurantFinder(SafetyEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    public List<RestaurantMatch> find(List<Restaurant> restaurants, UserProfile profile) {
        return List.of();
    }
}
