package br.com.pratoseguro.osm;

import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import java.util.List;

/** Porta para os dados reais do OpenStreetMap. Nos testes, é substituída por um dublê. */
public interface OsmGateway {

    /** Restaurantes, cafés e lanchonetes reais até 10 km da origem (com marcação de dieta) ou 800 m (todos). */
    List<Place> restaurantsNear(GeoPoint origin);

    /** Começa a consulta em segundo plano, para a busca seguinte já encontrar a resposta pronta. */
    void preparar(GeoPoint origin);

    /** Converte um endereço, bairro ou cidade digitado em coordenadas. */
    List<Local> geocode(String consulta);
}
