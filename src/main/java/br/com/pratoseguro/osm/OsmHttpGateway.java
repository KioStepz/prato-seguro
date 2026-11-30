package br.com.pratoseguro.osm;

import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Consulta o OpenStreetMap pela internet: Overpass (restaurantes) e Nominatim (endereços).
 * Guarda as respostas por 10 minutos para não sobrecarregar os serviços públicos.
 */
@Component
public class OsmHttpGateway implements OsmGateway {

    static final String OVERPASS = "https://overpass-api.de/api/interpreter";
    static final String NOMINATIM = "https://nominatim.openstreetmap.org/search";
    static final String USER_AGENT = "PratoSeguro/1.4 (projeto academico A3; https://github.com/KioStepz/prato-seguro)";
    private static final long VALIDADE_CACHE_MS = 10 * 60 * 1000L;

    private final RestClient http;
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    private record Entrada(long criadaEm, List<Place> places) {
        Entrada {
            places = List.copyOf(places);
        }
    }

    public OsmHttpGateway() {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(10_000);
        fabrica.setReadTimeout(30_000);
        this.http = RestClient.builder()
                .requestFactory(fabrica)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
    }

    @Override
    public List<Place> restaurantsNear(GeoPoint origin, int raioMetros) {
        String chave = String.format(Locale.ROOT, "%.3f,%.3f,%d", origin.latitude(), origin.longitude(), raioMetros);
        Entrada salva = cache.get(chave);
        if (salva != null && System.currentTimeMillis() - salva.criadaEm() < VALIDADE_CACHE_MS) {
            return salva.places();
        }
        try {
            String json = http.post()
                    .uri(OVERPASS)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body("data=" + URLEncoder.encode(OsmJson.overpassQuery(origin, raioMetros), StandardCharsets.UTF_8))
                    .retrieve()
                    .body(String.class);
            List<Place> places = OsmJson.parsePlaces(json);
            if (cache.size() > 200) {
                cache.clear();
            }
            cache.put(chave, new Entrada(System.currentTimeMillis(), places));
            return places;
        } catch (RestClientException e) {
            throw new OsmIndisponivelException("Overpass não respondeu", e);
        }
    }

    @Override
    public List<Local> geocode(String consulta) {
        URI uri = UriComponentsBuilder.fromHttpUrl(NOMINATIM)
                .queryParam("q", consulta)
                .queryParam("format", "jsonv2")
                .queryParam("limit", 5)
                .queryParam("countrycodes", "br")
                .encode()
                .build()
                .toUri();
        try {
            String json = http.get()
                    .uri(uri)
                    .header(HttpHeaders.ACCEPT_LANGUAGE, "pt-BR")
                    .retrieve()
                    .body(String.class);
            return OsmJson.parseLocais(json);
        } catch (RestClientException e) {
            throw new OsmIndisponivelException("Nominatim não respondeu", e);
        }
    }
}
