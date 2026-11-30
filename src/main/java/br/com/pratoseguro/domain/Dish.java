package br.com.pratoseguro.domain;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Set;

/**
 * Prato do cardápio.
 *
 * @param contains            alérgenos que são ingredientes do prato
 * @param mayContain          alérgenos com risco de contaminação cruzada ("pode conter")
 * @param allergenInfoDeclared se o restaurante declarou os alérgenos deste prato
 * @param lastVerified        data da última verificação da informação (pode ser nula)
 */
public record Dish(String name, Set<Allergen> contains, Set<Allergen> mayContain,
                   boolean allergenInfoDeclared, LocalDate lastVerified) {

    public Dish {
        contains = contains == null || contains.isEmpty() ? EnumSet.noneOf(Allergen.class) : EnumSet.copyOf(contains);
        mayContain = mayContain == null || mayContain.isEmpty() ? EnumSet.noneOf(Allergen.class) : EnumSet.copyOf(mayContain);
    }
}
