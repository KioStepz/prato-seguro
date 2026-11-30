package br.com.pratoseguro.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GeoPointTest {

    static final GeoPoint PRACA_DA_SE = new GeoPoint(-23.5503, -46.6339);
    static final GeoPoint MASP = new GeoPoint(-23.5614, -46.6559);
    static final GeoPoint RIO = new GeoPoint(-22.9068, -43.1729);

    @Test
    @DisplayName("Distância Praça da Sé → MASP é cerca de 2,56 km")
    void distanciaCurta() {
        assertEquals(2.56, Math.round(PRACA_DA_SE.distanceKmTo(MASP) * 100) / 100.0);
    }

    @Test
    @DisplayName("Distância São Paulo → Rio de Janeiro é cerca de 360,8 km")
    void distanciaLonga() {
        assertEquals(360.8, Math.round(PRACA_DA_SE.distanceKmTo(RIO) * 10) / 10.0);
    }

    @Test
    @DisplayName("Distância de um ponto até ele mesmo é zero")
    void mesmoPonto() {
        assertEquals(0.0, MASP.distanceKmTo(MASP));
    }

    @Test
    @DisplayName("Distância é simétrica")
    void simetrica() {
        assertTrue(Math.abs(PRACA_DA_SE.distanceKmTo(RIO) - RIO.distanceKmTo(PRACA_DA_SE)) < 1e-9);
    }

    @Test
    @DisplayName("Limites válidos: latitude ±90 e longitude ±180")
    void limitesValidos() {
        new GeoPoint(90, 180);
        new GeoPoint(-90, -180);
    }

    @Test
    @DisplayName("Latitude acima de 90 é rejeitada")
    void latitudeAlta() {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(90.0001, 0));
    }

    @Test
    @DisplayName("Latitude abaixo de -90 é rejeitada")
    void latitudeBaixa() {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(-90.0001, 0));
    }

    @Test
    @DisplayName("Longitude acima de 180 é rejeitada")
    void longitudeAlta() {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(0, 180.0001));
    }

    @Test
    @DisplayName("Longitude abaixo de -180 é rejeitada")
    void longitudeBaixa() {
        assertThrows(IllegalArgumentException.class, () -> new GeoPoint(0, -180.0001));
    }
}
