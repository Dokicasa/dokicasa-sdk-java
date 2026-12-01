package it.dokicasa.sdk.internal;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * ObjectMapper condiviso (thread-safe dopo la configurazione).
 *
 * <p>Uso interno: non fa parte dell'API pubblica.
 */
public final class Json {
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private Json() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }

    public static JsonNodeFactory nodes() {
        return JsonNodeFactory.instance;
    }

    /** Testo JSON di un valore qualsiasi (Map, List, JsonNode, POJO). */
    public static String encode(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Valore non serializzabile in JSON: " + e.getOriginalMessage(), e);
        }
    }

    /** Decodifica un JSON; lancia IOException se non e' valido. */
    public static JsonNode decode(String text) throws IOException {
        return MAPPER.readTree(text);
    }

    /** Converte un valore qualsiasi in albero JSON. */
    public static JsonNode toTree(Object value) {
        try {
            return MAPPER.valueToTree(value);
        } catch (IllegalArgumentException e) {
            throw new UncheckedIOException(new IOException(e.getMessage(), e));
        }
    }
}
