package br.com.pratoseguro.osm;

import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Consulta o OpenStreetMap pela internet: Overpass (restaurantes) e Nominatim (endereços).
 *
 * <p>O gargalo medido é a fila dos servidores públicos (~12 s até na menor consulta), então a
 * estratégia é consultar menos: (1) guarda cada consulta por 6 horas, por local arredondado a ~1 km,
 * e consultas iguais em andamento são compartilhadas; (2) {@link #preparar} começa a consulta
 * antes do clique em buscar; (3) se o servidor mais rápido não responder em 4 s, consulta também
 * o outro e usa a primeira resposta válida.
 */
@Component
public class OsmHttpGateway implements OsmGateway {

    private static final Logger LOG = LoggerFactory.getLogger(OsmHttpGateway.class);
    /** Ordem pelo tempo medido em 30/11/2026 a partir de São Paulo: maps.mail.ru 13 s, overpass-api.de 36 s. */
    static final List<String> SERVIDORES_OVERPASS = List.of(
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter",
            "https://overpass-api.de/api/interpreter");
    static final String NOMINATIM = "https://nominatim.openstreetmap.org/search";
    static final String USER_AGENT = "PratoSeguro/1.5 (projeto academico A3; https://github.com/KioStepz/prato-seguro)";
    private static final long VALIDADE_CACHE_MS = 6 * 60 * 60 * 1000L;
    private static final long ESPERA_ANTES_DO_ESPELHO_MS = 4_000;
    private static final long ESPERA_MAXIMA_S = 65;

    private final RestClient http;
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    private final Map<String, Entrada> cache = new ConcurrentHashMap<>();

    private record Entrada(long criadaEm, CompletableFuture<List<Place>> futuro) {
        boolean valida() {
            return System.currentTimeMillis() - criadaEm < VALIDADE_CACHE_MS && !futuro.isCompletedExceptionally();
        }
    }

    public OsmHttpGateway() {
        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(8_000);
        fabrica.setReadTimeout(70_000);
        this.http = RestClient.builder()
                .requestFactory(fabrica)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .build();
    }

    @Override
    public List<Place> restaurantsNear(GeoPoint origin) {
        // Arredonda para ~1 km: buscas próximas reaproveitam a mesma consulta (o retângulo tem folga para isso).
        GeoPoint centro = new GeoPoint(Math.round(origin.latitude() * 100) / 100.0, Math.round(origin.longitude() * 100) / 100.0);
        String chave = String.format(Locale.ROOT, "%.2f,%.2f", centro.latitude(), centro.longitude());
        if (cache.size() > 200) {
            cache.clear();
        }
        Entrada entrada = cache.compute(chave, (k, atual) -> atual != null && atual.valida()
                ? atual
                : new Entrada(System.currentTimeMillis(),
                        CompletableFuture.supplyAsync(() -> OsmJson.parsePlaces(consultarOverpass(OsmJson.overpassQuery(centro))), executor)));
        try {
            return entrada.futuro().get(ESPERA_MAXIMA_S, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            cache.remove(chave, entrada);
            if (e.getCause() instanceof OsmIndisponivelException osm) {
                throw osm;
            }
            throw new OsmIndisponivelException("Falha ao consultar o OpenStreetMap", e);
        } catch (TimeoutException e) {
            cache.remove(chave, entrada);
            throw new OsmIndisponivelException("OpenStreetMap demorou demais", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OsmIndisponivelException("Consulta interrompida", e);
        }
    }

    @Override
    public void preparar(GeoPoint origin) {
        executor.execute(() -> {
            try {
                restaurantsNear(origin);
            } catch (OsmIndisponivelException e) {
                LOG.debug("Pré-carregamento falhou; a busca tentará de novo", e);
            }
        });
    }

    /** Servidor mais rápido primeiro; se demorar mais de 4 s ou falhar, o outro entra na disputa. */
    String consultarOverpass(String consulta) {
        CompletableFuture<String> principal =
                CompletableFuture.supplyAsync(() -> post(SERVIDORES_OVERPASS.get(0), consulta), executor);
        try {
            return principal.get(ESPERA_ANTES_DO_ESPELHO_MS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException | ExecutionException e) {
            LOG.debug("Overpass principal lento ou com falha; consultando também o espelho", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OsmIndisponivelException("Consulta interrompida", e);
        }
        CompletableFuture<String> espelho =
                CompletableFuture.supplyAsync(() -> post(SERVIDORES_OVERPASS.get(1), consulta), executor);
        try {
            return primeiroComSucesso(principal, espelho).get(ESPERA_MAXIMA_S, TimeUnit.SECONDS);
        } catch (ExecutionException | TimeoutException e) {
            throw new OsmIndisponivelException("Nenhum servidor Overpass respondeu", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new OsmIndisponivelException("Consulta interrompida", e);
        }
    }

    /** Completa com o primeiro resultado bem-sucedido; só falha se os dois falharem. */
    static <T> CompletableFuture<T> primeiroComSucesso(CompletableFuture<T> a, CompletableFuture<T> b) {
        CompletableFuture<T> resultado = new CompletableFuture<>();
        AtomicInteger falhas = new AtomicInteger();
        a.whenComplete((valor, erro) -> concluir(resultado, falhas, valor, erro));
        b.whenComplete((valor, erro) -> concluir(resultado, falhas, valor, erro));
        return resultado;
    }

    private static <T> void concluir(CompletableFuture<T> resultado, AtomicInteger falhas, T valor, Throwable erro) {
        if (erro == null) {
            resultado.complete(valor);
        } else if (falhas.incrementAndGet() == 2) {
            resultado.completeExceptionally(erro);
        }
    }

    private String post(String servidor, String consulta) {
        try {
            return http.post()
                    .uri(servidor)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body("data=" + URLEncoder.encode(consulta, StandardCharsets.UTF_8))
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException e) {
            throw new OsmIndisponivelException("Overpass não respondeu: " + servidor, e);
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
