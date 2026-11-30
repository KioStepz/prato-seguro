package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SafetyEvaluatorTest {

    static final LocalDate HOJE = LocalDate.of(2026, 11, 20);
    SafetyEvaluator evaluator;

    @BeforeEach
    void setUp() {
        Clock fixo = Clock.fixed(HOJE.atStartOfDay(ZoneId.of("America/Sao_Paulo")).toInstant(),
                ZoneId.of("America/Sao_Paulo"));
        evaluator = new SafetyEvaluator(fixo);
    }

    static Dish prato(Set<Allergen> contem, Set<Allergen> podeConter, boolean declarado) {
        return new Dish("Prato", contem, podeConter, declarado, HOJE);
    }

    static Set<Allergen> nenhum() {
        return EnumSet.noneOf(Allergen.class);
    }

    @Test
    @DisplayName("Prato sem alérgenos declarados é DESCONHECIDO, nunca SEGURO")
    void pratoSemInformacaoEhDesconhecido() {
        Dish dish = prato(nenhum(), nenhum(), false);
        assertEquals(Verdict.DESCONHECIDO,
                evaluator.evaluate(dish, UserProfile.withDefaults(Restriction.CELIACO)).verdict());
    }

    @Test
    @DisplayName("Prato que contém glúten é INSEGURO para celíaco")
    void pratoComGlutenEhInseguroParaCeliaco() {
        Dish dish = prato(EnumSet.of(Allergen.GLUTEN), nenhum(), true);
        assertEquals(Verdict.INSEGURO,
                evaluator.evaluate(dish, UserProfile.withDefaults(Restriction.CELIACO)).verdict());
    }

    @Test
    @DisplayName("Prato sem alérgenos do perfil e informação recente é SEGURO")
    void pratoSemAlergenosDoPerfilEhSeguro() {
        Dish dish = prato(EnumSet.of(Allergen.OVO), nenhum(), true);
        assertEquals(Verdict.SEGURO,
                evaluator.evaluate(dish, UserProfile.withDefaults(Restriction.CELIACO)).verdict());
    }

    @Test
    @DisplayName("Traços de glúten tornam o prato INSEGURO para celíaco (restrição severa)")
    void tracosParaRestricaoSeveraSaoInseguros() {
        Dish dish = prato(nenhum(), EnumSet.of(Allergen.GLUTEN), true);
        assertEquals(Verdict.INSEGURO,
                evaluator.evaluate(dish, UserProfile.withDefaults(Restriction.CELIACO)).verdict());
    }

    @Test
    @DisplayName("Traços de lactose geram ATENCAO para intolerância leve")
    void tracosParaRestricaoLeveGeramAtencao() {
        Dish dish = prato(nenhum(), EnumSet.of(Allergen.LACTOSE), true);
        assertEquals(Verdict.ATENCAO,
                evaluator.evaluate(dish, UserProfile.withDefaults(Restriction.INTOLERANCIA_LACTOSE)).verdict());
    }

    @Test
    @DisplayName("Informação verificada há muito tempo rebaixa SEGURO para ATENCAO")
    void informacaoAntigaGeraAtencao() {
        Dish dish = new Dish("Prato", nenhum(), nenhum(), true, HOJE.minusDays(365));
        assertEquals(Verdict.ATENCAO,
                evaluator.evaluate(dish, UserProfile.withDefaults(Restriction.CELIACO)).verdict());
    }
}
