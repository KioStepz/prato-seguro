package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes baseados em propriedades: em vez de exemplos escolhidos a dedo, geramos milhares
 * de pratos e perfis aleatórios (semente fixa, reproduzível) e verificamos invariantes de
 * segurança que precisam valer para TODOS eles.
 */
class SafetyEvaluatorPropertiesTest {

    static final int CASOS = 2_000;
    static final long SEMENTE = 20261203L;
    static final LocalDate HOJE = LocalDate.of(2026, 11, 20);

    SafetyEvaluator evaluator;
    Random random;

    @BeforeEach
    void setUp() {
        ZoneId sp = ZoneId.of("America/Sao_Paulo");
        evaluator = new SafetyEvaluator(Clock.fixed(HOJE.atStartOfDay(sp).toInstant(), sp));
        random = new Random(SEMENTE);
    }

    // ---------- geradores ----------

    <E extends Enum<E>> Set<E> subconjunto(Class<E> tipo, double probabilidade) {
        Set<E> s = EnumSet.noneOf(tipo);
        for (E e : tipo.getEnumConstants()) {
            if (random.nextDouble() < probabilidade) {
                s.add(e);
            }
        }
        return s;
    }

    Dish pratoAleatorio() {
        LocalDate verificado = random.nextInt(10) == 0 ? null : HOJE.minusDays(random.nextInt(400));
        return new Dish("p", subconjunto(Allergen.class, 0.15), subconjunto(Allergen.class, 0.15),
                random.nextInt(8) != 0, verificado);
    }

    UserProfile perfilAleatorio() {
        Map<Restriction, Severity> m = new EnumMap<>(Restriction.class);
        Restriction[] todas = Restriction.values();
        m.put(todas[random.nextInt(todas.length)], Severity.values()[random.nextInt(2)]);
        for (Restriction r : todas) {
            if (random.nextDouble() < 0.2) {
                m.put(r, Severity.values()[random.nextInt(2)]);
            }
        }
        return UserProfile.of(m);
    }

    /** Ordem de risco: SEGURO < ATENCAO < INSEGURO. DESCONHECIDO não entra na comparação. */
    static int risco(Verdict v) {
        return switch (v) {
            case SEGURO -> 0;
            case ATENCAO -> 1;
            case INSEGURO -> 2;
            case DESCONHECIDO -> throw new IllegalArgumentException("sem ordem");
        };
    }

    // ---------- propriedades ----------

    @Test
    @DisplayName("P1: sem declaração do restaurante, o veredito é sempre DESCONHECIDO")
    void semDeclaracaoNuncaSeguro() {
        for (int i = 0; i < CASOS; i++) {
            Dish d = pratoAleatorio();
            UserProfile p = perfilAleatorio();
            Verdict v = evaluator.evaluate(d, p).verdict();
            assertEquals(!d.allergenInfoDeclared(), v == Verdict.DESCONHECIDO, "caso " + i + ": " + d);
        }
    }

    @Test
    @DisplayName("P2: SEGURO implica nenhum alérgeno do perfil no prato, nem como traço")
    void seguroImplicaSemAlergenos() {
        for (int i = 0; i < CASOS; i++) {
            Dish d = pratoAleatorio();
            UserProfile p = perfilAleatorio();
            if (evaluator.evaluate(d, p).verdict() == Verdict.SEGURO) {
                Set<Allergen> noPrato = EnumSet.noneOf(Allergen.class);
                noPrato.addAll(d.contains());
                noPrato.addAll(d.mayContain());
                noPrato.retainAll(p.allergens());
                assertTrue(noPrato.isEmpty(), "caso " + i + ": " + d);
            }
        }
    }

    @Test
    @DisplayName("P3: se o prato contém um alérgeno do perfil, é INSEGURO")
    void conterAlergenoEhInseguro() {
        for (int i = 0; i < CASOS; i++) {
            Dish d = pratoAleatorio();
            UserProfile p = perfilAleatorio();
            Set<Allergen> comum = EnumSet.noneOf(Allergen.class);
            comum.addAll(d.contains());
            comum.retainAll(p.allergens());
            if (d.allergenInfoDeclared() && !comum.isEmpty()) {
                assertEquals(Verdict.INSEGURO, evaluator.evaluate(d, p).verdict(), "caso " + i + ": " + d);
            }
        }
    }

    @Test
    @DisplayName("P4: traço de alérgeno de restrição SEVERA é INSEGURO, mesmo com outras restrições leves")
    void tracoDeRestricaoSeveraEhInseguro() {
        for (int i = 0; i < CASOS; i++) {
            Dish d = pratoAleatorio();
            UserProfile p = perfilAleatorio();
            boolean tracoSevero = d.mayContain().stream()
                    .anyMatch(a -> p.severityFor(a).filter(s -> s == Severity.SEVERA).isPresent());
            if (d.allergenInfoDeclared() && tracoSevero) {
                assertEquals(Verdict.INSEGURO, evaluator.evaluate(d, p).verdict(),
                        "caso " + i + ": prato=" + d + " perfil=" + p.restrictions());
            }
        }
    }

    @Test
    @DisplayName("P5: acrescentar uma restrição ao perfil nunca deixa um prato mais seguro")
    void maisRestricoesNuncaMelhoramVeredito() {
        for (int i = 0; i < CASOS; i++) {
            Dish d = pratoAleatorio();
            if (!d.allergenInfoDeclared()) {
                continue;
            }
            UserProfile p = perfilAleatorio();
            Map<Restriction, Severity> ampliado = p.restrictions();
            Restriction extra = Restriction.values()[random.nextInt(Restriction.values().length)];
            ampliado.merge(extra, Severity.values()[random.nextInt(2)], (a, b) -> a.compareTo(b) >= 0 ? a : b);
            int antes = risco(evaluator.evaluate(d, p).verdict());
            int depois = risco(evaluator.evaluate(d, UserProfile.of(ampliado)).verdict());
            assertFalse(depois < antes, "caso " + i + ": prato=" + d + " perfil=" + p.restrictions()
                    + " ampliado=" + ampliado);
        }
    }
}
