package br.com.pratoseguro.api;

import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import br.com.pratoseguro.domain.RestaurantFinder;
import br.com.pratoseguro.domain.Restriction;
import br.com.pratoseguro.domain.Severity;
import br.com.pratoseguro.domain.UserProfile;
import br.com.pratoseguro.osm.Local;
import br.com.pratoseguro.osm.OsmGateway;
import br.com.pratoseguro.osm.OsmIndisponivelException;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RestaurantController {

    static final int LIMITE_RESULTADOS = 60;

    private final RestaurantFinder finder;
    private final OsmGateway osm;
    private final MeterRegistry meterRegistry;

    public RestaurantController(RestaurantFinder finder, OsmGateway osm, MeterRegistry meterRegistry) {
        this.finder = finder;
        this.osm = osm;
        this.meterRegistry = meterRegistry;
    }

    /** Lista as restrições disponíveis para montar o perfil. */
    @GetMapping("/restricoes")
    public List<String> restricoes() {
        return Arrays.stream(Restriction.values()).map(Enum::name).toList();
    }

    /**
     * Restaurantes reais (OpenStreetMap) perto da origem, do mais próximo ao mais distante, com o
     * veredito para o perfil.
     */
    @GetMapping("/restaurantes")
    public List<PlaceResponse> buscar(@RequestParam(required = false) List<Restriction> restricoes,
                                      @RequestParam(required = false) List<Restriction> severas,
                                      @RequestParam(required = false) Double lat,
                                      @RequestParam(required = false) Double lon,
                                      @RequestParam(defaultValue = "5") double raioKm) {
        if (lat == null || lon == null) {
            throw new IllegalArgumentException("Informe a localização (latitude e longitude)");
        }
        if (raioKm < 0.5 || raioKm > 10) {
            throw new IllegalArgumentException("O raio deve ficar entre 0,5 e 10 km");
        }
        Map<Restriction, Severity> perfil = new EnumMap<>(Restriction.class);
        if (restricoes != null) {
            restricoes.forEach(r -> perfil.put(r, r.defaultSeverity()));
        }
        if (severas != null) {
            severas.forEach(r -> perfil.put(r, Severity.SEVERA));
        }
        UserProfile profile = UserProfile.of(perfil);
        GeoPoint origem = new GeoPoint(lat, lon);
        List<Place> lugares = meterRegistry.timer("pratoseguro.osm.consulta").record(() -> osm.restaurantsNear(origem));
        List<PlaceResponse> resultado = finder.rankPlaces(lugares == null ? List.of() : lugares, profile, origem)
                .stream()
                .filter(m -> m.distanceKm() <= raioKm)
                .limit(LIMITE_RESULTADOS)
                .map(PlaceResponse::from)
                .toList();
        meterRegistry.counter("pratoseguro.buscas", "resultado", resultado.isEmpty() ? "vazio" : "com_resultado")
                .increment();
        return resultado;
    }

    /** Começa a buscar restaurantes perto da origem em segundo plano, assim que o local é escolhido. */
    @GetMapping("/preparar")
    public ResponseEntity<Void> preparar(@RequestParam double lat, @RequestParam double lon) {
        osm.preparar(new GeoPoint(lat, lon));
        return ResponseEntity.accepted().build();
    }

    /** Busca de endereço, bairro ou cidade digitado. */
    @GetMapping("/local")
    public List<Local> local(@RequestParam(required = false) String q) {
        if (q == null || q.isBlank() || q.trim().length() < 3) {
            throw new IllegalArgumentException("Digite ao menos 3 letras do endereço");
        }
        return osm.geocode(q.trim());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> requisicaoInvalida(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
    }

    @ExceptionHandler(OsmIndisponivelException.class)
    public ResponseEntity<Map<String, String>> mapaIndisponivel(OsmIndisponivelException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("erro", "O OpenStreetMap não respondeu agora. Tente de novo em alguns segundos."));
    }
}
