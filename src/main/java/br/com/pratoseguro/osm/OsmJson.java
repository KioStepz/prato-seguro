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
    /** Lugares sem nenhuma marcação de dieta só entram até esta distância, para a lista não ficar enorme. */
    static final int RAIO_MAXIMO_SEM_MARCACAO = 800;

    private OsmJson() {
    }

    /**
     * Consulta Overpass: restaurantes/cafés/lanchonetes com alguma marcação diet:* no raio pedido,
     * mais todos os lugares com nome a até 800 m (ou o raio, se menor).
     */
    static String overpassQuery(GeoPoint origem, int raioMetros) {
        String centro = String.format(Locale.ROOT, "%.7f,%.7f", origem.latitude(), origem.longitude());
        int raioSemMarcacao = Math.min(raioMetros, RAIO_MAXIMO_SEM_MARCACAO);
        String tipo = "[\"amenity\"~\"^(restaurant|cafe|fast_food)$\"][\"name\"]";
        return "[out:json][timeout:25];("
                + "nwr" + tipo + "[~\"^diet:\"~\".\"](around:" + raioMetros + "," + centro + ");"
                + "nwr" + tipo + "(around:" + raioSemMarcacao + "," + centro + ");"
                + ");out center tags 400;";
    }

    static List<Place> parsePlaces(String json) {
        JsonNode root = read(json);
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
