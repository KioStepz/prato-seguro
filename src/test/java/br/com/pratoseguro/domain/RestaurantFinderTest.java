package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.EnumSet;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RestaurantFinderTest {

    static final LocalDate HOJE = LocalDate.of(2026, 11, 20);
    RestaurantFinder finder;

    @BeforeEach
    void setUp() {
        ZoneId sp = ZoneId.of("America/Sao_Paulo");
        finder = new RestaurantFinder(new SafetyEvaluator(Clock.fixed(HOJE.atStartOfDay(sp).toInstant(), sp)));
    }

    static Dish seguro(String nome) {
        return new Dish(nome, EnumSet.noneOf(Allergen.class), EnumSet.noneOf(Allergen.class), true, HOJE);
    }

    static Dish comGluten(String nome) {
        return new Dish(nome, EnumSet.of(Allergen.GLUTEN), EnumSet.noneOf(Allergen.class), true, HOJE);
    }

    @Test
    @DisplayName("Restaurante sem nenhum prato seguro não aparece na busca")
    void excluiRestauranteSemPratoSeguro() {
        Restaurant pizzaria = new Restaurant("1", "Pizzaria", "Centro", "São Paulo", List.of(comGluten("Pizza")));
        Restaurant saudavel = new Restaurant("2", "Saudável", "Centro", "São Paulo", List.of(seguro("Salada")));
        List<RestaurantMatch> r = finder.find(List.of(pizzaria, saudavel), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals(1, r.size());
        assertEquals("Saudável", r.get(0).restaurant().name());
    }

    @Test
    @DisplayName("Restaurantes com mais pratos seguros aparecem primeiro")
    void ordenaPorQuantidadeDePratosSeguros() {
        Restaurant um = new Restaurant("1", "Um", "Centro", "São Paulo", List.of(seguro("A"), comGluten("B")));
        Restaurant dois = new Restaurant("2", "Dois", "Centro", "São Paulo", List.of(seguro("A"), seguro("B")));
        List<RestaurantMatch> r = finder.find(List.of(um, dois), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals("Dois", r.get(0).restaurant().name());
    }

    @Test
    @DisplayName("Empate em pratos seguros é desempatado pelo nome")
    void desempatePorNome() {
        Restaurant zeta = new Restaurant("1", "Zeta", "Centro", "São Paulo", List.of(seguro("A")));
        Restaurant alfa = new Restaurant("2", "Alfa", "Centro", "São Paulo", List.of(seguro("A")));
        List<RestaurantMatch> r = finder.find(List.of(zeta, alfa), UserProfile.withDefaults(Restriction.CELIACO));
        assertEquals(List.of("Alfa", "Zeta"), r.stream().map(m -> m.restaurant().name()).toList());
    }

    @Test
    @DisplayName("Contagens de pratos seguros e em atenção são exibidas corretamente")
    void contagens() {
        Dish antigo = new Dish("Antigo", EnumSet.noneOf(Allergen.class), EnumSet.noneOf(Allergen.class), true,
                HOJE.minusDays(300));
        Restaurant r1 = new Restaurant("1", "Misto", "Centro", "São Paulo",
                List.of(seguro("A"), seguro("B"), antigo, comGluten("C")));
        RestaurantMatch m = finder.find(List.of(r1), UserProfile.withDefaults(Restriction.CELIACO)).get(0);
        assertEquals(2L, m.safeCount());
        assertEquals(1L, m.cautionCount());
        assertEquals(4, m.dishes().size());
    }
}
