package br.com.pratoseguro.api;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.eq;

import br.com.pratoseguro.domain.Allergen;
import br.com.pratoseguro.domain.DietDeclaration;
import br.com.pratoseguro.domain.DietSupport;
import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import br.com.pratoseguro.osm.Local;
import br.com.pratoseguro.osm.OsmGateway;
import br.com.pratoseguro.osm.OsmIndisponivelException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/** API com o OpenStreetMap substituído por um dublê: nenhum teste acessa a internet. */
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class RestaurantControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    OsmGateway osm;

    static final Place PERTO_SEM_INFO = new Place("node/1", "Lanchonete da Esquina", "burger", null,
            new GeoPoint(-23.5505, -46.6340), new DietDeclaration(Map.of()), "https://www.openstreetmap.org/node/1");
    static final Place LONGE_SEM_GLUTEN = new Place("way/2", "Padaria Sem Glúten", "bakery", "Rua A, 10",
            new GeoPoint(-23.5600, -46.6400), new DietDeclaration(Map.of(Allergen.GLUTEN, DietSupport.ONLY)),
            "https://www.openstreetmap.org/way/2");

    @Test
    void listaRestricoes() throws Exception {
        mvc.perform(get("/api/restricoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem("CELIACO")));
    }

    @Test
    void buscaOrdenaPorDistanciaComVereditoEMapa() throws Exception {
        when(osm.restaurantsNear(any())).thenReturn(List.of(LONGE_SEM_GLUTEN, PERTO_SEM_INFO));
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO")
                        .param("lat", "-23.5503").param("lon", "-46.6339"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome").value("Lanchonete da Esquina"))
                .andExpect(jsonPath("$[0].veredito").value("DESCONHECIDO"))
                .andExpect(jsonPath("$[1].veredito").value("SEGURO"))
                .andExpect(jsonPath("$[1].endereco").value("Rua A, 10"))
                .andExpect(jsonPath("$[1].motivos[0]").value("Declara cardápio 100% sem glúten"))
                .andExpect(jsonPath("$[1].mapsUrl").value("https://www.google.com/maps/search/?api=1&query=-23.560000%2C-46.640000"))
                .andExpect(jsonPath("$[1].osmUrl", startsWith("https://www.openstreetmap.org/")));
    }

    @Test
    void restauranteForaDoRaioNaoAparece() throws Exception {
        when(osm.restaurantsNear(any())).thenReturn(List.of(LONGE_SEM_GLUTEN, PERTO_SEM_INFO));
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO")
                        .param("lat", "-23.5503").param("lon", "-46.6339").param("raioKm", "0.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Lanchonete da Esquina"));
    }

    @Test
    void semLocalizacaoRetorna400() throws Exception {
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO").param("lat", "-23.5"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void coordenadaOuRaioInvalidosRetornam400() throws Exception {
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO").param("lat", "95").param("lon", "0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO")
                        .param("lat", "-23.5").param("lon", "-46.6").param("raioKm", "50"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void semRestricaoRetorna400() throws Exception {
        mvc.perform(get("/api/restaurantes").param("lat", "-23.5").param("lon", "-46.6"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void openStreetMapForaDoArRetorna503() throws Exception {
        when(osm.restaurantsNear(any())).thenThrow(new OsmIndisponivelException("fora", null));
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO").param("lat", "-23.5").param("lon", "-46.6"))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void buscaDeEnderecoDigitado() throws Exception {
        when(osm.geocode(anyString())).thenReturn(List.of(new Local("Avenida Paulista, São Paulo", -23.5614, -46.6559)));
        mvc.perform(get("/api/local").param("q", "Avenida Paulista"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Avenida Paulista, São Paulo"))
                .andExpect(jsonPath("$[0].lat").value(-23.5614));
    }

    @Test
    void enderecoMuitoCurtoRetorna400() throws Exception {
        mvc.perform(get("/api/local").param("q", "ab")).andExpect(status().isBadRequest());
    }

    @Test
    void raioPadraoEhCincoQuilometros() throws Exception {
        Place aQuatroKm = new Place("node/9", "A quatro km", null, null, new GeoPoint(-23.5863, -46.6339),
                new DietDeclaration(Map.of(Allergen.GLUTEN, DietSupport.ONLY)), null);
        when(osm.restaurantsNear(any())).thenReturn(List.of(aQuatroKm));
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO").param("lat", "-23.5503").param("lon", "-46.6339"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void prepararComecaABuscaEmSegundoPlano() throws Exception {
        mvc.perform(get("/api/preparar").param("lat", "-23.5503").param("lon", "-46.6339"))
                .andExpect(status().isAccepted());
        verify(osm).preparar(eq(new GeoPoint(-23.5503, -46.6339)));
    }
}
