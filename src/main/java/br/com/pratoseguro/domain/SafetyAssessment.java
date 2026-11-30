package br.com.pratoseguro.domain;

import java.util.List;

/** Veredito e os motivos exibidos ao usuário. */
public record SafetyAssessment(Verdict verdict, List<String> reasons) {
    public SafetyAssessment {
        reasons = List.copyOf(reasons);
    }
}
