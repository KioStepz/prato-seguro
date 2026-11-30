package br.com.pratoseguro.domain;

import java.util.EnumSet;
import java.util.Set;

/** Restrições alimentares que o usuário pode declarar no perfil. */
public enum Restriction {
    CELIACO(Severity.SEVERA, EnumSet.of(Allergen.GLUTEN)),
    INTOLERANCIA_LACTOSE(Severity.LEVE, EnumSet.of(Allergen.LACTOSE)),
    ALERGIA_FRUTOS_DO_MAR(Severity.SEVERA, EnumSet.of(Allergen.CRUSTACEOS, Allergen.MOLUSCOS)),
    ALERGIA_PEIXE(Severity.SEVERA, EnumSet.of(Allergen.PEIXES)),
    ALERGIA_AMENDOIM(Severity.SEVERA, EnumSet.of(Allergen.AMENDOIM)),
    ALERGIA_CASTANHAS(Severity.SEVERA, EnumSet.of(Allergen.CASTANHAS)),
    ALERGIA_OVO(Severity.SEVERA, EnumSet.of(Allergen.OVO)),
    ALERGIA_SOJA(Severity.SEVERA, EnumSet.of(Allergen.SOJA));

    private final Severity defaultSeverity;
    private final Set<Allergen> allergens;

    Restriction(Severity defaultSeverity, Set<Allergen> allergens) {
        this.defaultSeverity = defaultSeverity;
        this.allergens = allergens;
    }

    public Severity defaultSeverity() {
        return defaultSeverity;
    }

    public Set<Allergen> allergens() {
        return EnumSet.copyOf(allergens);
    }
}
