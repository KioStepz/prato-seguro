package br.com.pratoseguro.domain;

import java.util.EnumMap;
import java.util.Map;

/** Declaração do restaurante, alérgeno por alérgeno. Alérgeno ausente = sem informação. */
public record DietDeclaration(Map<Allergen, DietSupport> support) {

    public DietDeclaration {
        support = support == null || support.isEmpty() ? new EnumMap<>(Allergen.class) : new EnumMap<>(support);
    }

    public DietSupport supportFor(Allergen allergen) {
        return support.getOrDefault(allergen, DietSupport.UNKNOWN);
    }

    /**
     * Converte as marcações do OpenStreetMap em declaração.
     *
     * <p>Diretas: diet:gluten_free → glúten; diet:lactose_free → lactose. Derivadas (só "only" ou
     * "yes", porque "no" vegano não diz nada sobre um alérgeno): diet:vegan → lactose, ovo, peixe e
     * frutos do mar; diet:vegetarian → peixe e frutos do mar. A marcação direta tem prioridade.
     */
    public static DietDeclaration fromOsmTags(Map<String, String> tags) {
        Map<Allergen, DietSupport> m = new EnumMap<>(Allergen.class);
        if (tags == null) {
            return new DietDeclaration(m);
        }
        DietSupport vegan = derived(tags.get("diet:vegan"));
        DietSupport vegetarian = best(vegan, derived(tags.get("diet:vegetarian")));
        put(m, Allergen.LACTOSE, vegan);
        put(m, Allergen.OVO, vegan);
        put(m, Allergen.PEIXES, vegetarian);
        put(m, Allergen.CRUSTACEOS, vegetarian);
        put(m, Allergen.MOLUSCOS, vegetarian);
        put(m, Allergen.GLUTEN, DietSupport.fromOsm(tags.get("diet:gluten_free")));
        put(m, Allergen.LACTOSE, DietSupport.fromOsm(tags.get("diet:lactose_free")));
        return new DietDeclaration(m);
    }

    private static DietSupport derived(String value) {
        DietSupport s = DietSupport.fromOsm(value);
        return s == DietSupport.ONLY || s == DietSupport.YES ? s : DietSupport.UNKNOWN;
    }

    private static DietSupport best(DietSupport a, DietSupport b) {
        if (a == DietSupport.ONLY || b == DietSupport.ONLY) {
            return DietSupport.ONLY;
        }
        return a == DietSupport.YES || b == DietSupport.YES ? DietSupport.YES : DietSupport.UNKNOWN;
    }

    private static void put(Map<Allergen, DietSupport> m, Allergen allergen, DietSupport value) {
        if (value != DietSupport.UNKNOWN) {
            m.put(allergen, value);
        }
    }
}
