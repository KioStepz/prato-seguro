package br.com.pratoseguro.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Perfil alimentar do usuário: cada restrição com sua severidade. */
public final class UserProfile {

    private final Map<Restriction, Severity> restrictions;

    private UserProfile(Map<Restriction, Severity> restrictions) {
        this.restrictions = new EnumMap<>(restrictions);
    }

    public static UserProfile of(Map<Restriction, Severity> restrictions) {
        if (restrictions == null || restrictions.isEmpty()) {
            throw new IllegalArgumentException("Perfil precisa de ao menos uma restrição");
        }
        return new UserProfile(restrictions);
    }

    /** Cria o perfil usando a severidade padrão de cada restrição. */
    public static UserProfile withDefaults(Restriction... restrictions) {
        Map<Restriction, Severity> map = new EnumMap<>(Restriction.class);
        for (Restriction r : restrictions) {
            map.put(r, r.defaultSeverity());
        }
        return of(map);
    }

    public Set<Allergen> allergens() {
        Set<Allergen> all = EnumSet.noneOf(Allergen.class);
        restrictions.keySet().forEach(r -> all.addAll(r.allergens()));
        return all;
    }

    /** Severidade mais alta entre as restrições que cobrem o alérgeno. */
    public Optional<Severity> severityFor(Allergen allergen) {
        Severity worst = null;
        for (Map.Entry<Restriction, Severity> e : restrictions.entrySet()) {
            if (e.getKey().allergens().contains(allergen)
                    && (worst == null || e.getValue().compareTo(worst) > 0)) {
                worst = e.getValue();
            }
        }
        return Optional.ofNullable(worst);
    }

    public Map<Restriction, Severity> restrictions() {
        return new EnumMap<>(restrictions);
    }
}
