package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DietDeclarationTest {

    @Test
    @DisplayName("Valores do OpenStreetMap: only, yes, limited, no e desconhecidos")
    void valoresOsm() {
        assertEquals(DietSupport.ONLY, DietSupport.fromOsm("only"));
        assertEquals(DietSupport.YES, DietSupport.fromOsm("yes"));
        assertEquals(DietSupport.YES, DietSupport.fromOsm("limited"));
        assertEquals(DietSupport.NO, DietSupport.fromOsm("no"));
        assertEquals(DietSupport.UNKNOWN, DietSupport.fromOsm("talvez"));
        assertEquals(DietSupport.UNKNOWN, DietSupport.fromOsm(null));
        assertEquals(DietSupport.ONLY, DietSupport.fromOsm(" Only "));
    }

    @Test
    @DisplayName("diet:gluten_free e diet:lactose_free mapeiam direto para glúten e lactose")
    void marcacoesDiretas() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:gluten_free", "only", "diet:lactose_free", "yes"));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.GLUTEN));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.LACTOSE));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.AMENDOIM));
    }

    @Test
    @DisplayName("Restaurante 100% vegano é livre de lactose, ovo, peixe e frutos do mar")
    void veganoTotal() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "only"));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.LACTOSE));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.OVO));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.PEIXES));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.CRUSTACEOS));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.MOLUSCOS));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.GLUTEN));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.SOJA));
    }

    @Test
    @DisplayName("Opções veganas viram 'tem opções' para lactose e ovo")
    void opcoesVeganas() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "yes"));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.LACTOSE));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.OVO));
    }

    @Test
    @DisplayName("Restaurante 100% vegetariano: peixe e frutos do mar só por dedução (achado 3 da 2ª revisão); nada sobre lactose e ovo")
    void vegetariano() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegetarian", "only"));
        assertEquals(DietSupport.VEGETARIAN_ONLY, d.supportFor(Allergen.PEIXES));
        assertEquals(DietSupport.VEGETARIAN_ONLY, d.supportFor(Allergen.CRUSTACEOS));
        assertEquals(DietSupport.VEGETARIAN_ONLY, d.supportFor(Allergen.MOLUSCOS));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.LACTOSE));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.OVO));
    }

    @Test
    @DisplayName("Marcação específica tem prioridade sobre a derivada de vegano")
    void especificaPrevalece() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "only", "diet:lactose_free", "no"));
        assertEquals(DietSupport.NO, d.supportFor(Allergen.LACTOSE));
    }

    @Test
    @DisplayName("Vegano 'only' prevalece sobre vegetariano 'yes'; 'no' vegano não diz nada sobre lactose")
    void combinacoesDerivadas() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "only", "diet:vegetarian", "yes"));
        assertEquals(DietSupport.ONLY, d.supportFor(Allergen.PEIXES));
        DietDeclaration vegetarianoComOpcoesVeganas = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "yes", "diet:vegetarian", "only"));
        assertEquals(DietSupport.VEGETARIAN_ONLY, vegetarianoComOpcoesVeganas.supportFor(Allergen.PEIXES));
        assertEquals(DietSupport.YES, vegetarianoComOpcoesVeganas.supportFor(Allergen.LACTOSE));
        DietDeclaration semVegano = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "no"));
        assertEquals(DietSupport.UNKNOWN, semVegano.supportFor(Allergen.LACTOSE));
    }

    @Test
    @DisplayName("Sem marcações (ou nulas), tudo é sem informação")
    void semMarcacoes() {
        assertEquals(DietSupport.UNKNOWN, DietDeclaration.fromOsmTags(Map.of()).supportFor(Allergen.GLUTEN));
        assertEquals(DietSupport.UNKNOWN, DietDeclaration.fromOsmTags(null).supportFor(Allergen.GLUTEN));
        assertEquals(DietSupport.UNKNOWN, new DietDeclaration(null).supportFor(Allergen.OVO));
    }

    @Test
    @DisplayName("Opções veganas também valem como 'tem opções' para peixe e frutos do mar")
    void opcoesVeganasCobremPeixe() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegan", "yes"));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.PEIXES));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.MOLUSCOS));
    }

    @Test
    @DisplayName("Só opções vegetarianas: 'tem opções' para peixe, nada sobre lactose")
    void opcoesVegetarianas() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:vegetarian", "yes"));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.PEIXES));
        assertEquals(DietSupport.YES, d.supportFor(Allergen.CRUSTACEOS));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.LACTOSE));
    }

    @Test
    @DisplayName("Sem marcação vegana ou vegetariana, peixe e frutos do mar ficam sem informação")
    void semVeganoNemVegetariano() {
        DietDeclaration d = DietDeclaration.fromOsmTags(Map.of("diet:gluten_free", "only"));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.PEIXES));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.CRUSTACEOS));
        assertEquals(DietSupport.UNKNOWN, d.supportFor(Allergen.OVO));
    }
}
