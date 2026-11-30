package br.com.pratoseguro.api;

import br.com.pratoseguro.domain.Place;
import br.com.pratoseguro.domain.PlaceMatch;
import java.util.List;
import java.util.Locale;

/** Restaurante real devolvido pela busca. */
public record PlaceResponse(String id, String nome, String cozinha, String endereco, double distanciaKm,
                            String veredito, List<String> motivos, String mapsUrl, String osmUrl) {

    public PlaceResponse {
        motivos = List.copyOf(motivos);
    }

    static PlaceResponse from(PlaceMatch m) {
        Place p = m.place();
        return new PlaceResponse(p.id(), p.name(), p.cuisine(), p.address(), m.distanceKm(),
                m.assessment().verdict().name(), m.assessment().reasons(), linkMaps(p), p.sourceUrl());
    }

    /** Google Maps na coordenada exata do restaurante (sem chave de API). */
    static String linkMaps(Place p) {
        return String.format(Locale.ROOT, "https://www.google.com/maps/search/?api=1&query=%.6f%%2C%.6f",
                p.location().latitude(), p.location().longitude());
    }
}
