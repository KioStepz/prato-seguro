package br.com.pratoseguro.osm;

/** O OpenStreetMap (Overpass ou Nominatim) não respondeu ou respondeu algo inválido. */
public class OsmIndisponivelException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public OsmIndisponivelException(String message, Throwable cause) {
        super(message, cause);
    }
}
