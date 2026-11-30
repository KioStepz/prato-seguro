package br.com.pratoseguro.domain;

import java.util.Comparator;
import java.util.List;

/** Busca restaurantes com pratos seguros para o perfil. */
public class RestaurantFinder {

    private final SafetyEvaluator evaluator;

    public RestaurantFinder(SafetyEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    /** Retorna restaurantes com ao menos um prato SEGURO, do que tem mais pratos seguros ao que tem menos. */
    public List<RestaurantMatch> find(List<Restaurant> restaurants, UserProfile profile) {
        return restaurants.stream()
                .map(r -> match(r, profile))
                .filter(m -> m.safeCount() > 0)
                .sorted(Comparator.comparingLong(RestaurantMatch::safeCount).reversed()
                        .thenComparing(m -> m.restaurant().name()))
                .toList();
    }

    private RestaurantMatch match(Restaurant restaurant, UserProfile profile) {
        List<DishResult> results = restaurant.dishes().stream()
                .map(d -> new DishResult(d, evaluator.evaluate(d, profile)))
                .toList();
        long safe = results.stream().filter(d -> d.assessment().verdict() == Verdict.SEGURO).count();
        long caution = results.stream().filter(d -> d.assessment().verdict() == Verdict.ATENCAO).count();
        return new RestaurantMatch(restaurant, results, safe, caution);
    }
}
