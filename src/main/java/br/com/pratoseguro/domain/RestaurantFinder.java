package br.com.pratoseguro.domain;

import java.util.Comparator;
import java.util.List;

/** Busca restaurantes com pratos seguros para o perfil. */
public class RestaurantFinder {

    private static final Comparator<RestaurantMatch> MAIS_SEGUROS_PRIMEIRO =
            Comparator.comparingLong(RestaurantMatch::safeCount).reversed()
                    .thenComparing(m -> m.restaurant().name());

    private final SafetyEvaluator evaluator;

    public RestaurantFinder(SafetyEvaluator evaluator) {
        this.evaluator = evaluator;
    }

    /** Retorna restaurantes com ao menos um prato SEGURO, do que tem mais pratos seguros ao que tem menos. */
    public List<RestaurantMatch> find(List<Restaurant> restaurants, UserProfile profile) {
        return restaurants.stream()
                .map(r -> match(r, profile, null))
                .filter(m -> m.safeCount() > 0)
                .sorted(MAIS_SEGUROS_PRIMEIRO)
                .toList();
    }

    /**
     * Mesmo filtro de segurança de {@link #find}, ordenado do restaurante mais próximo da origem ao mais
     * distante. Restaurantes sem localização vão para o fim. Empates seguem a ordem de {@link #find}.
     */
    public List<RestaurantMatch> findNearest(List<Restaurant> restaurants, UserProfile profile, GeoPoint origin) {
        return restaurants.stream()
                .map(r -> match(r, profile, origin))
                .filter(m -> m.safeCount() > 0)
                .sorted(Comparator.comparing(RestaurantMatch::distanceKm,
                                Comparator.nullsLast(Comparator.<Double>naturalOrder()))
                        .thenComparing(MAIS_SEGUROS_PRIMEIRO))
                .toList();
    }

    /** Avalia restaurantes reais e ordena do mais próximo da origem ao mais distante. */
    public List<PlaceMatch> rankPlaces(List<Place> places, UserProfile profile, GeoPoint origin) {
        return places.stream()
                .map(p -> new PlaceMatch(p, evaluator.evaluatePlace(p.diet(), profile), origin.distanceKmTo(p.location())))
                .sorted(Comparator.comparingDouble(PlaceMatch::distanceKm).thenComparing(m -> m.place().name()))
                .toList();
    }

    private RestaurantMatch match(Restaurant restaurant, UserProfile profile, GeoPoint origin) {
        List<DishResult> results = restaurant.dishes().stream()
                .map(d -> new DishResult(d, evaluator.evaluate(d, profile)))
                .toList();
        long safe = results.stream().filter(d -> d.assessment().verdict() == Verdict.SEGURO).count();
        long caution = results.stream().filter(d -> d.assessment().verdict() == Verdict.ATENCAO).count();
        Double distance = origin == null || restaurant.location() == null
                ? null
                : origin.distanceKmTo(restaurant.location());
        return new RestaurantMatch(restaurant, results, safe, caution, distance);
    }
}
