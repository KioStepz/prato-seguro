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
     * frutos do mar; diet:vegetarian → peixe e frutos do mar. Restaurante 100% vegetariano vira
     * {@link DietSupport#VEGETARIAN_ONLY} (no máximo ATENÇÃO — achado 3 da 2ª revisão), salvo se for
     * também 100% vegano. Nada é deduzido sobre glúten. A marcação direta tem prioridade.
     */
    public static DietDeclaration fromOsmTags(Map<String, String> tags) {
        Map<Allergen, DietSupport> m = new EnumMap<>(Allergen.class);
        if (tags == null) {
            return new DietDeclaration(m);
        }
        DietSupport vegan = derived(tags.get("diet:vegan"));
        DietSupport vegetarian = vegetarianFor(vegan, derived(tags.get("diet:vegetarian")));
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

    /** Peixe e frutos do mar: 100% vegano > 100% vegetariano > tem opções > sem informação. */
    private static DietSupport vegetarianFor(DietSupport vegan, DietSupport vegetarian) {
        if (vegan == DietSupport.ONLY) {
            return DietSupport.ONLY;
        }
        if (vegetarian == DietSupport.ONLY) {
            return DietSupport.VEGETARIAN_ONLY;
        }
        return vegan == DietSupport.YES || vegetarian == DietSupport.YES ? DietSupport.YES : DietSupport.UNKNOWN;
    }

    private static void put(Map<Allergen, DietSupport> m, Allergen allergen, DietSupport value) {
        if (value != DietSupport.UNKNOWN) {
            m.put(allergen, value);
        }
    }
}
