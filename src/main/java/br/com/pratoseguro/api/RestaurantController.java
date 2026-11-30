package br.com.pratoseguro.api;

import br.com.pratoseguro.domain.Restriction;
import br.com.pratoseguro.domain.RestaurantFinder;
import br.com.pratoseguro.domain.Severity;
import br.com.pratoseguro.domain.UserProfile;
import br.com.pratoseguro.repository.RestaurantRepository;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RestaurantController {

    private final RestaurantFinder finder;
    private final RestaurantRepository repository;
    private final MeterRegistry meterRegistry;

    public RestaurantController(RestaurantFinder finder, RestaurantRepository repository, MeterRegistry meterRegistry) {
        this.finder = finder;
        this.repository = repository;
        this.meterRegistry = meterRegistry;
    }

    /** Lista as restrições disponíveis para montar o perfil. */
    @GetMapping("/restricoes")
    public List<String> restricoes() {
        return Arrays.stream(Restriction.values()).map(Enum::name).toList();
    }

    /**
     * Busca restaurantes seguros.
     *
     * @param restricoes restrições do usuário, com severidade padrão
     * @param severas    restrições que o usuário quer tratar como severas (sem tolerância a traços)
     */
    @GetMapping("/restaurantes")
    public List<RestaurantResponse> buscar(@RequestParam(required = false) List<Restriction> restricoes,
                                           @RequestParam(required = false) List<Restriction> severas) {
        Map<Restriction, Severity> perfil = new EnumMap<>(Restriction.class);
        if (restricoes != null) {
            restricoes.forEach(r -> perfil.put(r, r.defaultSeverity()));
        }
        if (severas != null) {
            severas.forEach(r -> perfil.put(r, Severity.SEVERA));
        }
        List<RestaurantResponse> resultado = finder.find(repository.findAll(), UserProfile.of(perfil)).stream()
                .map(RestaurantResponse::from)
                .toList();
        meterRegistry.counter("pratoseguro.buscas", "resultado", resultado.isEmpty() ? "vazio" : "com_resultado")
                .increment();
        return resultado;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> requisicaoInvalida(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("erro", e.getMessage()));
    }
}
