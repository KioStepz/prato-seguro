package br.com.pratoseguro.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.pratoseguro.domain.Allergen;
import br.com.pratoseguro.domain.Dish;
import br.com.pratoseguro.domain.Restaurant;
import br.com.pratoseguro.domain.RestaurantFinder;
import br.com.pratoseguro.domain.RestaurantMatch;
import br.com.pratoseguro.domain.SafetyAssessment;
import br.com.pratoseguro.domain.SafetyEvaluator;
import br.com.pratoseguro.domain.UserProfile;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Entao;
import io.cucumber.java.pt.Quando;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PassosPratoSeguro {

    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate HOJE = LocalDate.of(2026, 11, 20);

    private final SafetyEvaluator evaluator = new SafetyEvaluator(Clock.fixed(HOJE.atStartOfDay(SP).toInstant(), SP));
    private final List<Restaurant> restaurantes = new ArrayList<>();
    private UserProfile perfil;
    private Dish prato;
    private SafetyAssessment resultado;
    private List<RestaurantMatch> encontrados;

    @Dado("que eu tenho {string}")
    public void queEuTenho(String restricao) {
        perfil = UserProfile.withDefaults(Termos.traduz(Termos.RESTRICOES, restricao));
    }

    @E("o restaurante informou que o prato {string} contém {string}")
    public void pratoContem(String nome, String alergeno) {
        prato = new Dish(nome, EnumSet.of(Termos.traduz(Termos.ALERGENOS, alergeno)), Set.of(), true, HOJE);
    }

    @E("o restaurante informou que o prato {string} pode conter traços de {string}")
    public void pratoPodeConter(String nome, String alergeno) {
        prato = new Dish(nome, Set.of(), EnumSet.of(Termos.traduz(Termos.ALERGENOS, alergeno)), true, HOJE);
    }

    @E("o restaurante não informou os alérgenos do prato {string}")
    public void pratoSemInformacao(String nome) {
        prato = new Dish(nome, Set.of(), Set.of(), false, null);
    }

    @E("o restaurante verificou o prato {string} há {int} dias sem alérgenos")
    public void pratoVerificadoHa(String nome, int dias) {
        prato = new Dish(nome, Set.of(), Set.of(), true, HOJE.minusDays(dias));
    }

    @E("existe o restaurante {string} com os pratos:")
    public void existeRestaurante(String nome, List<Map<String, String>> linhas) {
        List<Dish> pratos = linhas.stream().map(l -> {
            String contem = l.get("contém");
            Set<Allergen> alergenos = EnumSet.noneOf(Allergen.class);
            if (contem != null && !contem.isBlank()) {
                Arrays.stream(contem.split(",")).forEach(t -> alergenos.add(Termos.traduz(Termos.ALERGENOS, t)));
            }
            return new Dish(l.get("prato"), alergenos, Set.of(), true, HOJE);
        }).toList();
        restaurantes.add(new Restaurant(String.valueOf(restaurantes.size() + 1), nome, "Centro", "São Paulo", pratos));
    }

    @Quando("eu consulto o prato")
    public void consultoOPrato() {
        resultado = evaluator.evaluate(prato, perfil);
    }

    @Quando("eu busco restaurantes")
    public void buscoRestaurantes() {
        encontrados = new RestaurantFinder(evaluator).find(restaurantes, perfil);
    }

    @Entao("o app mostra o prato como {string}")
    public void mostraComo(String veredito) {
        assertEquals(Termos.traduz(Termos.VEREDITOS, veredito), resultado.verdict());
    }

    @E("explica o motivo {string}")
    public void explicaMotivo(String motivo) {
        assertTrue(resultado.reasons().contains(motivo), "Motivos: " + resultado.reasons());
    }

    @Entao("vejo apenas os restaurantes {string}")
    public void vejoApenas(String nomes) {
        List<String> esperados = Arrays.stream(nomes.split(",")).map(String::trim).toList();
        assertEquals(esperados, encontrados.stream().map(m -> m.restaurant().name()).toList());
    }
}
