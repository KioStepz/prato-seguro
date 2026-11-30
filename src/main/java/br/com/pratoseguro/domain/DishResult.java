package br.com.pratoseguro.domain;

/** Prato acompanhado da avaliação para o perfil consultado. */
public record DishResult(Dish dish, SafetyAssessment assessment) {
}
