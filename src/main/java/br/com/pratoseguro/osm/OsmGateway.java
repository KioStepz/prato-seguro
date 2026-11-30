package br.com.pratoseguro.osm;

import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import java.util.List;

/** Porta para os dados reais do OpenStreetMap. Nos testes, é substituída por um dublê. */
public interface OsmGateway {

    /** Restaurantes, cafés e lanchonetes reais perto da origem. */
    List<Place> restaurantsNear(GeoPoint origin, int raioMetros);

    /** Converte um endereço, bairro ou cidade digitado em coordenadas. */
    List<Local> geocode(String consulta);
}
