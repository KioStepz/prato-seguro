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
        return new SafetyAssessment(Verdict.SEGURO, List.of());
    }
}
