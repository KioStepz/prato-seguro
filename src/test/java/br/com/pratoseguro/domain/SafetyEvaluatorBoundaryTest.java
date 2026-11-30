package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Casos de caixa preta derivados do plano de testes (docs/plano-de-testes.md):
 * partições de equivalência e valores limite do SafetyEvaluator.
 */
class SafetyEvaluatorBoundaryTest {

    static final LocalDate HOJE = LocalDate.of(2026, 11, 20);
    SafetyEvaluator evaluator;
    UserProfile celiaco;

    @BeforeEach
    void setUp() {
        ZoneId sp = ZoneId.of("America/Sao_Paulo");
        evaluator = new SafetyEvaluator(Clock.fixed(HOJE.atStartOfDay(sp).toInstant(), sp));
        celiaco = UserProfile.withDefaults(Restriction.CELIACO);
    }

    static Dish semAlergenosVerificadoHa(long dias) {
        return new Dish("Arroz", Set.of(), Set.of(), true, HOJE.minusDays(dias));
    }

    // ---------- VL: validade da informação (limite = 180 dias) ----------

    @Test
    @DisplayName("VL-01: verificado hoje (0 dias) é SEGURO")
    void zeroDias() {
        assertEquals(Verdict.SEGURO, evaluator.evaluate(semAlergenosVerificadoHa(0), celiaco).verdict());
    }

    @Test
    @DisplayName("VL-02: verificado há 179 dias é SEGURO")
    void cento79Dias() {
        assertEquals(Verdict.SEGURO, evaluator.evaluate(semAlergenosVerificadoHa(179), celiaco).verdict());
    }

    @Test
    @DisplayName("VL-03: verificado há exatamente 180 dias ainda é SEGURO")
    void cento80Dias() {
        assertEquals(Verdict.SEGURO, evaluator.evaluate(semAlergenosVerificadoHa(180), celiaco).verdict());
    }

    @Test
    @DisplayName("VL-04: verificado há 181 dias vira ATENCAO, com motivo")
    void cento81Dias() {
        SafetyAssessment a = evaluator.evaluate(semAlergenosVerificadoHa(181), celiaco);
        assertEquals(Verdict.ATENCAO, a.verdict());
        assertEquals(List.of("Informação verificada há mais de 180 dias"), a.reasons());
    }

    @Test
    @DisplayName("VL-05: sem data de verificação vira ATENCAO")
    void semData() {
        Dish d = new Dish("Arroz", Set.of(), Set.of(), true, null);
        assertEquals(Verdict.ATENCAO, evaluator.evaluate(d, celiaco).verdict());
    }

    @Test
    @DisplayName("VL-07: data de verificação amanhã (futuro) é inválida e vira ATENCAO, com motivo")
    void dataNoFuturoUmDia() {
        Dish d = new Dish("Arroz", Set.of(), Set.of(), true, HOJE.plusDays(1));
        SafetyAssessment a = evaluator.evaluate(d, celiaco);
        assertEquals(Verdict.ATENCAO, a.verdict());
        assertEquals(List.of("Data de verificação da informação é inválida (no futuro)"), a.reasons());
    }

    @Test
    @DisplayName("VL-08: data de verificação um ano no futuro (erro de digitação) nunca vira SEGURO")
    void dataNoFuturoUmAno() {
        Dish d = new Dish("Arroz", Set.of(), Set.of(), true, HOJE.plusYears(1));
        assertEquals(Verdict.ATENCAO, evaluator.evaluate(d, celiaco).verdict());
    }

    @Test
    @DisplayName("VL-06: prato INSEGURO continua INSEGURO mesmo com informação antiga")
    void inseguroNaoViraAtencao() {
        Dish d = new Dish("Pão", Set.of(Allergen.GLUTEN), Set.of(), true, HOJE.minusDays(400));
        assertEquals(Verdict.INSEGURO, evaluator.evaluate(d, celiaco).verdict());
    }

    // ---------- PE: partições de perfil e de prato ----------

    @Test
    @DisplayName("PE-01: traço de alérgeno fora do perfil não afeta o veredito")
    void tracoForaDoPerfil() {
        Dish d = new Dish("Salada", Set.of(), Set.of(Allergen.AMENDOIM), true, HOJE);
        assertEquals(Verdict.SEGURO, evaluator.evaluate(d, celiaco).verdict());
    }

    @Test
    @DisplayName("PE-02: motivos listam todos os alérgenos do perfil contidos no prato")
    void motivosCompletos() {
        UserProfile p = UserProfile.withDefaults(Restriction.CELIACO, Restriction.INTOLERANCIA_LACTOSE);
        Dish d = new Dish("Lasanha", Set.of(Allergen.GLUTEN, Allergen.LACTOSE, Allergen.OVO), Set.of(), true, HOJE);
        SafetyAssessment a = evaluator.evaluate(d, p);
        assertEquals(Verdict.INSEGURO, a.verdict());
        assertEquals(List.of("Contém glúten", "Contém lactose"), a.reasons());
    }

    @Test
    @DisplayName("PE-03: lactose marcada como SEVERA não tolera traços")
    void lactoseSevera() {
        Map<Restriction, Severity> m = new EnumMap<>(Restriction.class);
        m.put(Restriction.INTOLERANCIA_LACTOSE, Severity.SEVERA);
        Dish d = new Dish("Salada", Set.of(), Set.of(Allergen.LACTOSE), true, HOJE);
        assertEquals(Verdict.INSEGURO, evaluator.evaluate(d, UserProfile.of(m)).verdict());
    }

    @Test
    @DisplayName("PE-04: traço leve + traço severo no mesmo prato = INSEGURO, com os dois motivos")
    void tracoLeveESevero() {
        UserProfile p = UserProfile.withDefaults(Restriction.INTOLERANCIA_LACTOSE, Restriction.ALERGIA_FRUTOS_DO_MAR);
        Dish d = new Dish("Arroz", Set.of(), EnumSet.of(Allergen.LACTOSE, Allergen.CRUSTACEOS), true, HOJE);
        SafetyAssessment a = evaluator.evaluate(d, p);
        assertEquals(Verdict.INSEGURO, a.verdict());
        assertEquals(List.of("Pode conter traços de lactose", "Pode conter traços de crustáceos (camarão, lagosta, caranguejo)"), a.reasons());
    }
}
