package br.com.pratoseguro.osm;

import br.com.pratoseguro.domain.DietDeclaration;
import br.com.pratoseguro.domain.GeoPoint;
import br.com.pratoseguro.domain.Place;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Monta as consultas e lê as respostas JSON do Overpass e do Nominatim. */
final class OsmJson {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    /** Meia largura (km) do retângulo de lugares com marcação de dieta: 10 km + folga do arredondamento do cache. */
    static final double MEIA_LARGURA_COM_MARCACAO_KM = 11.2;
    /** Meia largura (km) do retângulo de lugares sem marcação: cerca de 800 m + folga do arredondamento. */
    static final double MEIA_LARGURA_SEM_MARCACAO_KM = 1.6;
    private static final List<String> MARCACOES = List.of("diet:gluten_free", "diet:lactose_free", "diet:vegan", "diet:vegetarian");

    private OsmJson() {
    }

    /**
     * Consulta Overpass por retângulo (bbox), que medimos ser quase 2x mais rápida que por círculo
     * (around): restaurantes/cafés/lanchonetes com cada marcação de dieta em ~11 km, mais todos os
     * lugares com nome em ~1,6 km. A distância exata é calculada depois, no domínio.
     */
    static String overpassQuery(GeoPoint centro) {
        String tipo = "[\"amenity\"~\"^(restaurant|cafe|fast_food)$\"]";
        String grande = bbox(centro, MEIA_LARGURA_COM_MARCACAO_KM);
        StringBuilder q = new StringBuilder("[out:json][timeout:60];(");
        for (String marcacao : MARCACOES) {
            q.append("nwr[\"").append(marcacao).append("\"]").append(tipo).append('(').append(grande).append(");");
        }
        q.append("nwr").append(tipo).append("[\"name\"](").append(bbox(centro, MEIA_LARGURA_SEM_MARCACAO_KM)).append(");");
        return q.append(");out center tags qt;").toString();
    }

    /** "sul,oeste,norte,leste" de um quadrado com meia largura em km ao redor do centro. */
    static String bbox(GeoPoint c, double meiaLarguraKm) {
        double dLat = meiaLarguraKm / 111.32;
        double dLon = meiaLarguraKm / (111.32 * Math.cos(Math.toRadians(c.latitude())));
        return String.format(Locale.ROOT, "%.5f,%.5f,%.5f,%.5f",
                Math.max(-90, c.latitude() - dLat), Math.max(-180, c.longitude() - dLon),
                Math.min(90, c.latitude() + dLat), Math.min(180, c.longitude() + dLon));
    }

    static List<Place> parsePlaces(String json) {
        JsonNode root = read(json);
        String aviso = root.path("remark").asText("");
        if (aviso.contains("runtime error")) {
            // O servidor estourou o tempo e devolveu lista vazia: tratar como falha para não guardar no cache.
            throw new OsmIndisponivelException("Overpass interrompeu a consulta: " + aviso, null);
        }
        Map<String, Place> porId = new LinkedHashMap<>();
        for (JsonNode el : root.path("elements")) {
            JsonNode tagsNode = el.path("tags");
            String nome = tagsNode.path("name").asText(null);
            JsonNode coord = el.has("lat") ? el : el.path("center");
            if (nome == null || nome.isBlank() || !coord.has("lat") || !coord.has("lon")) {
                continue;
            }
            Map<String, String> tags = new HashMap<>();
            tagsNode.fields().forEachRemaining(f -> tags.put(f.getKey(), f.getValue().asText()));
            String id = el.path("type").asText() + "/" + el.path("id").asText();
            porId.put(id, new Place(id, nome, cozinha(tags.get("cuisine")), endereco(tags),
                    new GeoPoint(coord.path("lat").asDouble(), coord.path("lon").asDouble()),
                    DietDeclaration.fromOsmTags(tags), "https://www.openstreetmap.org/" + id));
        }
        return List.copyOf(porId.values());
    }

    static List<Local> parseLocais(String json) {
        List<Local> locais = new ArrayList<>();
        for (JsonNode n : read(json)) {
            if (n.has("lat") && n.has("lon")) {
                locais.add(new Local(n.path("display_name").asText(""), n.path("lat").asDouble(), n.path("lon").asDouble()));
            }
        }
        return List.copyOf(locais);
    }

    /** Primeiro tipo de cozinha, sem "_" (ex.: "japanese;sushi" → "japanese"). */
    static String cozinha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.split(";")[0].trim().replace('_', ' ');
    }

    /** "Rua X, 123" quando o mapa tem rua; nulo quando não tem. */
    static String endereco(Map<String, String> tags) {
        String rua = tags.get("addr:street");
        if (rua == null || rua.isBlank()) {
            return null;
        }
        String numero = tags.get("addr:housenumber");
        return numero == null || numero.isBlank() ? rua : rua + ", " + numero;
    }

    private static JsonNode read(String json) {
        try {
            return MAPPER.readTree(json == null ? "" : json);
        } catch (JsonProcessingException e) {
            throw new OsmIndisponivelException("Resposta inválida do OpenStreetMap", e);
        }
    }
}
