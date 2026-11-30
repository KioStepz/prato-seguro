package br.com.pratoseguro.domain;

import java.time.Clock;
import java.util.List;

/** Módulo crítico: decide se um prato é seguro para o perfil do usuário. */
public class SafetyEvaluator {

    private final Clock clock;

    public SafetyEvaluator(Clock clock) {
        this.clock = clock;
    }

    public SafetyAssessment evaluate(Dish dish, UserProfile profile) {
        if (!dish.allergenInfoDeclared()) {
            return new SafetyAssessment(Verdict.DESCONHECIDO,
                    List.of("O restaurante não informou os alérgenos deste prato"));
        }
        for (Allergen a : dish.contains()) {
            if (profile.allergens().contains(a)) {
                return new SafetyAssessment(Verdict.INSEGURO, List.of("Contém " + a));
            }
        }
        for (Allergen a : dish.mayContain()) {
            if (profile.allergens().contains(a)) {
                if (profile.severityFor(a).orElseThrow() == Severity.SEVERA) {
                    return new SafetyAssessment(Verdict.INSEGURO, List.of("Pode conter traços de " + a));
                }
                return new SafetyAssessment(Verdict.ATENCAO, List.of("Pode conter traços de " + a));
            }
        }
        if (dish.lastVerified() == null
                || java.time.temporal.ChronoUnit.DAYS.between(dish.lastVerified(), java.time.LocalDate.now(clock)) > 180) {
            return new SafetyAssessment(Verdict.ATENCAO, List.of("Informação verificada há mais de 180 dias"));
        }
        return new SafetyAssessment(Verdict.SEGURO, List.of());
    }
}
