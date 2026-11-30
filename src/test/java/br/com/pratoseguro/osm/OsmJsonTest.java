package br.com.pratoseguro.osm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.pratoseguro.domain.Allergen;
import br.com.pratoseguro.domain.DietSupport;
import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class OsmJsonTest {

    static final String OVERPASS = """
            {"elements":[
              {"type":"node","id":11,"lat":-23.55,"lon":-46.63,
               "tags":{"amenity":"restaurant","name":"Casa Sem Glúten","cuisine":"brazilian;regional",
                       "addr:street":"Rua Augusta","addr:housenumber":"100","diet:gluten_free":"only"}},
              {"type":"way","id":22,"center":{"lat":-23.56,"lon":-46.64},
               "tags":{"amenity":"cafe","name":"Café Vegano","diet:vegan":"only","addr:street":"Rua B"}},
              {"type":"node","id":33,"lat":-23.57,"lon":-46.65,"tags":{"amenity":"restaurant"}},
              {"type":"way","id":44,"tags":{"amenity":"restaurant","name":"Sem coordenada"}}
            ]}""";

    @Test
    void lePontosEAreasIgnorandoSemNomeOuSemCoordenada() {
        List<Place> places = OsmJson.parsePlaces(OVERPASS);
        assertEquals(2, places.size());
        Place casa = places.get(0);
        assertEquals("node/11", casa.id());
        assertEquals("Casa Sem Glúten", casa.name());
        assertEquals("brazilian", casa.cuisine());
        assertEquals("Rua Augusta, 100", casa.address());
        assertEquals(new GeoPoint(-23.55, -46.63), casa.location());
        assertEquals(DietSupport.ONLY, casa.diet().supportFor(Allergen.GLUTEN));
        assertEquals("https://www.openstreetmap.org/node/11", casa.sourceUrl());
        Place cafe = places.get(1);
        assertEquals(new GeoPoint(-23.56, -46.64), cafe.location());
        assertEquals("Rua B", cafe.address());
        assertNull(cafe.cuisine());
        assertEquals(DietSupport.ONLY, cafe.diet().supportFor(Allergen.LACTOSE));
    }

    @Test
    void enderecoSemRuaENulo() {
        assertNull(OsmJson.endereco(Map.of("addr:housenumber", "10")));
        assertEquals("Rua C", OsmJson.endereco(Map.of("addr:street", "Rua C", "addr:housenumber", " ")));
    }

    @Test
    void cozinhaPegaOPrimeiroTipoSemSublinhado() {
        assertEquals("coffee shop", OsmJson.cozinha("coffee_shop;cake"));
        assertNull(OsmJson.cozinha(" "));
    }

    @Test
    void consultaOverpassUsaRaioECentro() {
        String q = OsmJson.overpassQuery(new GeoPoint(-23.5503, -46.6339), 3000);
        assertTrue(q.contains("around:3000,-23.5503000,-46.6339000"));
        assertTrue(q.contains("around:800,-23.5503000,-46.6339000"));
        assertTrue(q.contains("[~\"^diet:\"~\".\"]"));
    }

    @Test
    void leResultadosDoNominatim() {
        List<Local> locais = OsmJson.parseLocais("""
                [{"display_name":"Avenida Paulista, Bela Vista, São Paulo","lat":"-23.5614","lon":"-46.6559"},
                 {"display_name":"sem coordenada"}]""");
        assertEquals(List.of(new Local("Avenida Paulista, Bela Vista, São Paulo", -23.5614, -46.6559)), locais);
    }

    @Test
    void respostaInvalidaViraOsmIndisponivel() {
        assertThrows(OsmIndisponivelException.class, () -> OsmJson.parsePlaces("<html>erro</html>"));
    }
}
