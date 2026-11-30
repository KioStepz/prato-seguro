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
}
