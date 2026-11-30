package br.com.pratoseguro.domain;

/** Restaurante real avaliado para o perfil, com a distância até a origem da busca. */
public record PlaceMatch(Place place, SafetyAssessment assessment, double distanceKm) {
}
