package it.dokicasa.sdk.exception;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 422: dati non validi (e il 500 "Tax Data not valid", codice {@code INVALID_TAX_CODE}).
 * {@link #fields()} ha i messaggi per campo.
 */
public class ValidationException extends ApiException {
    private static final long serialVersionUID = 1L;

    public ValidationException(String message, String errorCode, int status, JsonNode body, String method, String url) {
        super(message, errorCode, status, body, method, url);
    }

    /** Messaggi per campo (da {@code errors} o {@code data}); mappa vuota se non ce ne sono. */
    public Map<String, List<String>> fields() {
        JsonNode body = getBody();
        if (body == null || !body.isObject()) {
            return Collections.emptyMap();
        }
        JsonNode map = body.get("errors");
        if (map == null || map.isNull()) {
            map = body.get("data");
        }
        if (map == null || !map.isContainerNode()) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> fields = new LinkedHashMap<>();
        if (map.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> it = map.properties().iterator();
            while (it.hasNext()) {
                Map.Entry<String, JsonNode> entry = it.next();
                fields.put(entry.getKey(), messages(entry.getValue()));
            }
        } else {
            for (int i = 0; i < map.size(); i++) {
                fields.put(String.valueOf(i), messages(map.get(i)));
            }
        }
        return fields;
    }

    /** Richiesta identica gia' in corso o appena fatta: non e' un errore vero. */
    public boolean isDuplicate() {
        return fields().containsKey("duplicate");
    }

    private static List<String> messages(JsonNode value) {
        List<String> list = new ArrayList<>();
        if (value.isContainerNode()) {
            for (JsonNode item : value) {
                list.add(asString(item));
            }
        } else {
            list.add(asString(value));
        }
        return list;
    }

    private static String asString(JsonNode node) {
        return node.isValueNode() ? node.asText() : node.toString();
    }
}
