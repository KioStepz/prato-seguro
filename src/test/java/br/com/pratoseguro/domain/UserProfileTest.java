package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserProfileTest {

    @Test
    @DisplayName("Perfil vazio é rejeitado")
    void perfilVazio() {
        assertThrows(IllegalArgumentException.class, () -> UserProfile.of(new EnumMap<>(Restriction.class)));
    }

    @Test
    @DisplayName("Perfil nulo é rejeitado")
    void perfilNulo() {
        assertThrows(IllegalArgumentException.class, () -> UserProfile.of(null));
    }

    @Test
    @DisplayName("Frutos do mar cobre crustáceos e moluscos")
    void frutosDoMar() {
        assertEquals(Set.of(Allergen.CRUSTACEOS, Allergen.MOLUSCOS),
                UserProfile.withDefaults(Restriction.ALERGIA_FRUTOS_DO_MAR).allergens());
    }

    @Test
    @DisplayName("Severidade de alérgeno fora do perfil é vazia")
    void severidadeForaDoPerfil() {
        assertEquals(Optional.empty(), UserProfile.withDefaults(Restriction.CELIACO).severityFor(Allergen.LACTOSE));
    }

    @Test
    @DisplayName("Severidade considera só as restrições que cobrem o alérgeno")
    void severidadeSoDasRestricoesQueCobrem() {
        Map<Restriction, Severity> m = new EnumMap<>(Restriction.class);
        m.put(Restriction.CELIACO, Severity.SEVERA);
        m.put(Restriction.INTOLERANCIA_LACTOSE, Severity.LEVE);
        UserProfile p = UserProfile.of(m);
        assertEquals(Optional.of(Severity.LEVE), p.severityFor(Allergen.LACTOSE));
        assertEquals(Optional.of(Severity.SEVERA), p.severityFor(Allergen.GLUTEN));
    }

    @Test
    @DisplayName("Alterar o mapa devolvido não altera o perfil")
    void imutavel() {
        UserProfile p = UserProfile.withDefaults(Restriction.CELIACO);
        p.restrictions().put(Restriction.ALERGIA_OVO, Severity.SEVERA);
        assertTrue(p.severityFor(Allergen.OVO).isEmpty());
    }
}
