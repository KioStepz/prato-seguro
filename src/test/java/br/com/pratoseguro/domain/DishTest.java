package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DishTest {

    @Test
    @DisplayName("Listas nulas de alérgenos viram conjuntos vazios")
    void nulosViramVazios() {
        Dish d = new Dish("Prato", null, null, true, null);
        assertTrue(d.contains().isEmpty());
        assertTrue(d.mayContain().isEmpty());
    }

    @Test
    @DisplayName("Conjuntos vazios comuns (não EnumSet) são aceitos")
    void vaziosComuns() {
        Dish d = new Dish("Prato", Set.of(), Set.of(), true, null);
        assertTrue(d.contains().isEmpty());
        assertTrue(d.mayContain().isEmpty());
    }
}
