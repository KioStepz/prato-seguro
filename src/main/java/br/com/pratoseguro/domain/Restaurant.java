package br.com.pratoseguro.domain;

import java.util.List;

/**
 * Restaurante cadastrado com seu cardápio.
 *
 * @param address  endereço para exibição (pode ser nulo)
 * @param location coordenada para ordenar por proximidade (pode ser nula)
 */
public record Restaurant(String id, String name, String neighborhood, String city,
                         String address, GeoPoint location, List<Dish> dishes) {

    public Restaurant {
        dishes = List.copyOf(dishes);
    }

    /** Restaurante sem endereço nem localização. */
    public Restaurant(String id, String name, String neighborhood, String city, List<Dish> dishes) {
        this(id, name, neighborhood, city, null, null, dishes);
    }
}
