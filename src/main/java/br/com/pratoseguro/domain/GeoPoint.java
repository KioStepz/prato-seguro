package br.com.pratoseguro.domain;

/** Coordenada geográfica (graus decimais). */
public record GeoPoint(double latitude, double longitude) {

    private static final double RAIO_TERRA_KM = 6371.0;

    public GeoPoint {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordenada inválida: " + latitude + ", " + longitude);
        }
    }

    /** Distância em linha reta até outro ponto, em quilômetros (fórmula de Haversine). */
    public double distanceKmTo(GeoPoint other) {
        double lat1 = Math.toRadians(latitude);
        double lat2 = Math.toRadians(other.latitude);
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.sqrt(a));
    }
}
