package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import it.dokicasa.sdk.ApiValue;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * Base dei modelli delle risposte. Un modello tiene il JSON dell'API cosi' com'e' e gli accessori
 * lo leggono convertendo i tipi: un campo nuovo dell'API non rompe niente e resta leggibile con
 * {@link #get(String)} o {@link #raw()}.
 *
 * <p>Gli accessori non lanciano eccezioni su dati inattesi: restituiscono null (stringa vuota,
 * numero scritto male, data non valida). I modelli sono immutabili e thread-safe.
 */
public abstract class AbstractModel {
    private static final ZoneId ROME = ZoneId.of("Europe/Rome");
    private static final DateTimeFormatter SQL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JsonNode raw;

    protected AbstractModel(JsonNode raw) {
        this.raw = raw == null ? MissingNode.getInstance() : raw;
    }

    /** Il JSON dell'API, intero. */
    public JsonNode raw() {
        return raw;
    }

    /** Un campo qualsiasi, anche annidato con il punto (es. "immobile.score"); null se manca. */
    public JsonNode get(String path) {
        JsonNode node = dig(path);
        return node == null || node.isNull() || node.isMissingNode() ? null : node;
    }

    protected final JsonNode first(String... paths) {
        for (String path : paths) {
            JsonNode node = get(path);
            if (node != null) {
                return node;
            }
        }
        return null;
    }

    protected final String str(String... paths) {
        JsonNode node = first(paths);
        if (node == null || node.isContainerNode()) {
            return null;
        }
        String value = node.asText().trim();
        return value.isEmpty() ? null : value;
    }

    /** Stringa cosi' come arriva, senza togliere gli spazi: per i valori da rimandare identici all'API. */
    protected final String exactStr(String... paths) {
        JsonNode node = first(paths);
        if (node == null || !node.isValueNode()) {
            return null;
        }
        String value = node.asText();
        return value.isEmpty() ? null : value;
    }

    protected final Long integer(String... paths) {
        JsonNode node = first(paths);
        if (node == null) {
            return null;
        }
        if (node.isIntegralNumber()) {
            return node.asLong();
        }
        String text = node.asText().trim();
        return text.matches("-?\\d{1,18}") ? Long.valueOf(text) : null;
    }

    /** Intero con un valore di default quando manca o non e' un numero. */
    protected final long integerOr(long fallback, String... paths) {
        Long value = integer(paths);
        return value == null ? fallback : value;
    }

    /** Numero anche scritto all'italiana: "1.239,50" diventa 1239.50. */
    protected final BigDecimal decimal(String... paths) {
        JsonNode node = first(paths);
        if (node == null) {
            return null;
        }
        if (node.isNumber()) {
            return node.decimalValue();
        }
        String text = node.asText().replace(" ", "").replace("€", "").trim();
        if (text.isEmpty()) {
            return null;
        }
        if (text.contains(",")) {
            text = text.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected final Boolean bool(String... paths) {
        JsonNode node = first(paths);
        if (node == null) {
            return null;
        }
        if (node.isBoolean()) {
            return node.asBoolean();
        }
        String text = node.asText().trim().toLowerCase(java.util.Locale.ROOT);
        if (text.equals("1") || text.equals("true")) {
            return Boolean.TRUE;
        }
        return text.equals("0") || text.equals("false") ? Boolean.FALSE : null;
    }

    /** Data e ora: ISO 8601 (2026-12-01T10:00:00.000000Z) o SQL (2026-12-01 10:00:00, ora di Roma). */
    protected final OffsetDateTime dateTime(String... paths) {
        String text = str(paths);
        if (text == null) {
            return null;
        }
        try {
            return OffsetDateTime.parse(text);
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(text, SQL).atZone(ROME).toOffsetDateTime();
            } catch (DateTimeParseException e2) {
                return null;
            }
        }
    }

    protected final <E extends Enum<E> & ApiValue> E enumValue(Class<E> type, String... paths) {
        String text = str(paths);
        if (text == null) {
            return null;
        }
        for (E constant : type.getEnumConstants()) {
            if (constant.value().equals(text)) {
                return constant;
            }
        }
        return null;
    }

    protected final <M> M model(Function<JsonNode, M> factory, String... paths) {
        JsonNode node = first(paths);
        return node != null && node.isObject() ? factory.apply(node) : null;
    }

    /**
     * Lista di modelli. Accetta anche un oggetto (l'API e' PHP: un array con chiavi non consecutive
     * arriva come oggetto) e ne prende i valori in ordine.
     */
    protected final <M> List<M> listOf(Function<JsonNode, M> factory, String... paths) {
        JsonNode node = first(paths);
        if (node == null || !node.isContainerNode()) {
            return Collections.emptyList();
        }
        List<M> out = new ArrayList<>();
        for (JsonNode item : node) {
            if (item.isObject()) {
                out.add(factory.apply(item));
            }
        }
        return Collections.unmodifiableList(out);
    }

    /** Lista di stringhe (anche da numeri); gli elementi vuoti o non scalari si saltano. */
    protected final List<String> stringList(String... paths) {
        JsonNode node = first(paths);
        if (node == null || !node.isContainerNode()) {
            return Collections.emptyList();
        }
        List<String> out = new ArrayList<>();
        for (JsonNode item : node) {
            if (item.isValueNode() && !item.isNull() && !item.asText().isEmpty()) {
                out.add(item.asText());
            }
        }
        return Collections.unmodifiableList(out);
    }

    /** Lista di interi; gli elementi che non sono numeri interi si saltano. */
    protected final List<Long> longList(String... paths) {
        JsonNode node = first(paths);
        if (node == null || !node.isContainerNode()) {
            return Collections.emptyList();
        }
        List<Long> out = new ArrayList<>();
        for (JsonNode item : node) {
            if (item.isIntegralNumber()) {
                out.add(item.asLong());
            } else if (item.isTextual() && item.asText().trim().matches("-?\\d{1,18}")) {
                out.add(Long.valueOf(item.asText().trim()));
            }
        }
        return Collections.unmodifiableList(out);
    }

    /**
     * Mappa chiave -> modello, nell'ordine dell'API. L'API e' PHP: una mappa vuota arriva come
     * lista vuota [], e una con chiavi 0..n-1 come lista: le chiavi diventano gli indici.
     */
    protected final <M> Map<String, M> mapOf(Function<JsonNode, M> factory, String... paths) {
        JsonNode node = first(paths);
        if (node == null || !node.isContainerNode()) {
            return Collections.emptyMap();
        }
        Map<String, M> out = new LinkedHashMap<>();
        if (node.isObject()) {
            for (Map.Entry<String, JsonNode> field : node.properties()) {
                if (field.getValue().isObject()) {
                    out.put(field.getKey(), factory.apply(field.getValue()));
                }
            }
        } else {
            for (int i = 0; i < node.size(); i++) {
                if (node.get(i).isObject()) {
                    out.put(String.valueOf(i), factory.apply(node.get(i)));
                }
            }
        }
        return Collections.unmodifiableMap(out);
    }

    protected final Map<String, String> stringMap(String... paths) {
        JsonNode node = first(paths);
        if (node == null || !node.isObject()) {
            return Collections.emptyMap();
        }
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> field : node.properties()) {
            if (field.getValue().isValueNode()) {
                out.put(field.getKey(), field.getValue().asText());
            }
        }
        return Collections.unmodifiableMap(out);
    }

    private JsonNode dig(String path) {
        JsonNode direct = raw.get(path);
        if (direct != null) {
            return direct;
        }
        JsonNode current = raw;
        for (String segment : path.split("\\.")) {
            if (current == null || !current.isObject()) {
                return null;
            }
            current = current.get(segment);
        }
        return current;
    }

    @Override
    public boolean equals(Object o) {
        return o != null && o.getClass() == getClass() && raw.equals(((AbstractModel) o).raw);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), raw);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + raw;
    }
}
