package br.com.pratoseguro.api;

import br.com.pratoseguro.domain.RestaurantMatch;
import java.util.List;

/** Resposta da busca exposta pela API. */
public record RestaurantResponse(String id, String nome, String bairro, String cidade,
                                 long pratosSeguros, long pratosAtencao, List<DishResponse> pratos) {

    public RestaurantResponse {
        pratos = List.copyOf(pratos);
    }

    public record DishResponse(String nome, String veredito, List<String> motivos) {
        public DishResponse {
            motivos = List.copyOf(motivos);
        }
    }

    static RestaurantResponse from(RestaurantMatch m) {
        List<DishResponse> pratos = m.dishes().stream()
                .map(d -> new DishResponse(d.dish().name(), d.assessment().verdict().name(), d.assessment().reasons()))
                .toList();
        return new RestaurantResponse(m.restaurant().id(), m.restaurant().name(), m.restaurant().neighborhood(),
                m.restaurant().city(), m.safeCount(), m.cautionCount(), pratos);
    }
}
