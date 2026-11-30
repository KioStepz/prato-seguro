package br.com.pratoseguro.domain;

/**
 * Restaurante real vindo de uma fonte externa (OpenStreetMap), avaliado pela declaração do
 * restaurante como um todo, não por prato.
 */
public record Place(String id, String name, String cuisine, String address, GeoPoint location,
                    DietDeclaration diet, String sourceUrl) {
}
