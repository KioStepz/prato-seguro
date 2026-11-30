package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Veredito de restaurantes reais, pela declaração do restaurante como um todo. */
class PlaceSafetyTest {

    SafetyEvaluator evaluator;
    RestaurantFinder finder;

    @BeforeEach
    void setUp() {
        ZoneId sp = ZoneId.of("America/Sao_Paulo");
        evaluator = new SafetyEvaluator(Clock.fixed(LocalDate.of(2026, 11, 30).atStartOfDay(sp).toInstant(), sp));
        finder = new RestaurantFinder(evaluator);
    }

    static DietDeclaration dieta(Object... pares) {
        Map<Allergen, DietSupport> m = new EnumMap<>(Allergen.class);
        for (int i = 0; i < pares.length; i += 2) {
            m.put((Allergen) pares[i], (DietSupport) pares[i + 1]);
        }
        return new DietDeclaration(m);
    }

    @Test
    @DisplayName("100% sem glúten é SEGURO para celíaco, com o motivo")
    void totalmenteSemGluten() {
        SafetyAssessment a = evaluator.evaluatePlace(dieta(Allergen.GLUTEN, DietSupport.ONLY), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals(Verdict.SEGURO, a.verdict());
        assertEquals(List.of("Declara cardápio 100% sem glúten"), a.reasons());
    }

    @Test
    @DisplayName("Opções sem glúten geram ATENCAO: contaminação cruzada não informada")
    void opcoesSemGluten() {
        SafetyAssessment a = evaluator.evaluatePlace(dieta(Allergen.GLUTEN, DietSupport.YES), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals(Verdict.ATENCAO, a.verdict());
        assertEquals(List.of("Tem opções sem glúten; risco de contaminação cruzada não informado"), a.reasons());
    }

    @Test
    @DisplayName("Declara não ter opções sem glúten: INSEGURO")
    void semOpcoes() {
        SafetyAssessment a = evaluator.evaluatePlace(dieta(Allergen.GLUTEN, DietSupport.NO), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals(Verdict.INSEGURO, a.verdict());
        assertEquals(List.of("Informa que não tem opções sem glúten"), a.reasons());
    }

    @Test
    @DisplayName("Sem marcação: DESCONHECIDO, nunca SEGURO")
    void semMarcacao() {
        SafetyAssessment a = evaluator.evaluatePlace(dieta(), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals(Verdict.DESCONHECIDO, a.verdict());
        assertEquals(List.of("Sem informação sobre glúten"), a.reasons());
    }

    @Test
    @DisplayName("Várias restrições: o pior vence (INSEGURO > sem informação > atenção > seguro)")
    void piorVence() {
        UserProfile celiacoLactose = UserProfile.withDefaults(Restriction.CELIACO, Restriction.INTOLERANCIA_LACTOSE);
        assertEquals(Verdict.DESCONHECIDO, evaluator.evaluatePlace(
                dieta(Allergen.GLUTEN, DietSupport.ONLY), celiacoLactose).verdict());
        assertEquals(Verdict.ATENCAO, evaluator.evaluatePlace(
                dieta(Allergen.GLUTEN, DietSupport.ONLY, Allergen.LACTOSE, DietSupport.YES), celiacoLactose).verdict());
        assertEquals(Verdict.INSEGURO, evaluator.evaluatePlace(
                dieta(Allergen.LACTOSE, DietSupport.NO), celiacoLactose).verdict());
        assertEquals(Verdict.DESCONHECIDO, evaluator.evaluatePlace(
                dieta(Allergen.GLUTEN, DietSupport.YES), celiacoLactose).verdict());
        assertEquals(Verdict.SEGURO, evaluator.evaluatePlace(
                dieta(Allergen.GLUTEN, DietSupport.ONLY, Allergen.LACTOSE, DietSupport.ONLY), celiacoLactose).verdict());
    }

    @Test
    @DisplayName("Frutos do mar exige crustáceos e moluscos; motivos listam os dois")
    void frutosDoMar() {
        SafetyAssessment a = evaluator.evaluatePlace(dieta(Allergen.CRUSTACEOS, DietSupport.ONLY, Allergen.MOLUSCOS, DietSupport.ONLY),
                UserProfile.withDefaults(Restriction.ALERGIA_FRUTOS_DO_MAR));
        assertEquals(Verdict.SEGURO, a.verdict());
        assertEquals(2, a.reasons().size());
    }

    @Test
    @DisplayName("Ranking de restaurantes reais: do mais perto ao mais longe, com distância e veredito")
    void rankingPorDistancia() {
        GeoPoint origem = new GeoPoint(-23.5503, -46.6339);
        Place longe = new Place("node/1", "Longe", null, null, new GeoPoint(-23.5890, -46.6350),
                dieta(Allergen.GLUTEN, DietSupport.ONLY), "https://www.openstreetmap.org/node/1");
        Place perto = new Place("node/2", "Perto", null, null, new GeoPoint(-23.5510, -46.6340),
                dieta(), "https://www.openstreetmap.org/node/2");
        List<PlaceMatch> r = finder.rankPlaces(List.of(longe, perto), UserProfile.withDefaults(Restriction.CELIACO), origem);
        assertEquals(List.of("Perto", "Longe"), r.stream().map(m -> m.place().name()).toList());
        assertEquals(origem.distanceKmTo(perto.location()), r.get(0).distanceKm());
        assertEquals(Verdict.DESCONHECIDO, r.get(0).assessment().verdict());
        assertEquals(Verdict.SEGURO, r.get(1).assessment().verdict());
    }

    @Test
    @DisplayName("Mesma distância: ordem alfabética")
    void empateAlfabetico() {
        GeoPoint origem = new GeoPoint(-23.5503, -46.6339);
        GeoPoint mesmo = new GeoPoint(-23.5600, -46.6400);
        Place b = new Place("node/1", "Bravo", null, null, mesmo, dieta(), null);
        Place a = new Place("node/2", "Alfa", null, null, mesmo, dieta(), null);
        List<PlaceMatch> r = finder.rankPlaces(List.of(b, a), UserProfile.withDefaults(Restriction.CELIACO), origem);
        assertEquals(List.of("Alfa", "Bravo"), r.stream().map(m -> m.place().name()).toList());
    }
}
