package br.com.pratoseguro.osm;

/** Resultado da busca de endereço digitado (geocodificação). */
public record Local(String nome, double lat, double lon) {
}
