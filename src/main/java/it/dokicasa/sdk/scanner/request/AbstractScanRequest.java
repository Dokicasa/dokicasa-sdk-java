package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ApiValue;
import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.exception.InvalidRequestException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Base delle richieste tipizzate. Le sottoclassi sono generate dalla specifica
 * ({@code spec/scanner.json}): dichiarano i loro parametri ({@link ParamDef}), qui stanno la
 * validazione, la conversione verso l'API e i parametri comuni a tutte le ricerche.
 *
 * <p>Le richieste sono immutabili e thread-safe. Si creano col builder, che valida in
 * {@code build()}; {@code toBuilder()} parte da una richiesta esistente per variarla.
 */
public abstract class AbstractScanRequest implements ScanRequest {

    /** Tipo di un parametro. */
    protected enum Kind { STRING, INTEGER, NUMBER, BOOLEAN, ENUM, LIST }

    /** Definizione di un parametro, generata dalla specifica. */
    protected static final class ParamDef {
        final String name;
        final Kind kind;
        /** true, false, "sdk" (l'SDK lo chiede anche se l'API no), "without:altro", "with:altro". */
        final String required;
        final Class<? extends Enum<?>> enumType;
        final Map<String, String> wire;
        final Pattern regex;
        final String hint;
        /** Per le liste vale per ogni elemento, come regex e hint. */
        final Integer minLength;
        final Integer maxLength;
        /** Interi o decimali (0.5): si confrontano come BigDecimal. */
        final BigDecimal min;
        final BigDecimal max;
        /** Tipo degli elementi di una lista (STRING o INTEGER). */
        final Kind items;
        final Integer maxItems;

        private ParamDef(String name, Kind kind, String required, Class<? extends Enum<?>> enumType, Map<String, String> wire,
                         String regex, String hint, Integer minLength, Integer maxLength, Number min, Number max, Kind items, Integer maxItems) {
            this.name = name;
            this.kind = kind;
            this.required = required;
            this.enumType = enumType;
            this.wire = wire == null ? Collections.emptyMap() : wire;
            this.regex = regex == null ? null : Pattern.compile(regex);
            this.hint = hint;
            this.minLength = minLength;
            this.maxLength = maxLength;
            this.min = min == null ? null : new BigDecimal(min.toString());
            this.max = max == null ? null : new BigDecimal(max.toString());
            this.items = items == null ? Kind.STRING : items;
            this.maxItems = maxItems;
        }

        /** Usato dal codice generato. */
        protected static ParamDef of(String name, Kind kind, String required, Class<? extends Enum<?>> enumType, Map<String, String> wire,
                                     String regex, String hint, Integer minLength, Integer maxLength, Number min, Number max,
                                     Kind items, Integer maxItems) {
            return new ParamDef(name, kind, required, enumType, wire, regex, hint, minLength, maxLength, min, max, items, maxItems);
        }

        boolean isRequired() {
            return "true".equals(required) || "sdk".equals(required);
        }
    }

    /** Combinazione vietata: quando i campi in {@code when} hanno quei valori, {@code forbid} non e' ammesso. */
    protected static final class CrossRule {
        final Map<String, String> when;
        final Map<String, List<String>> forbid;
        final String message;

        private CrossRule(Map<String, String> when, Map<String, List<String>> forbid, String message) {
            this.when = when;
            this.forbid = forbid;
            this.message = message;
        }

        /** Usato dal codice generato. */
        protected static CrossRule of(Map<String, String> when, Map<String, List<String>> forbid, String message) {
            return new CrossRule(when, forbid, message);
        }
    }

    private final Map<String, Object> values;
    private final String webhook;
    private final String callback;
    private final Boolean forceRefresh;
    private final Map<String, Object> extra;

    protected AbstractScanRequest(Builder<?, ?> builder) {
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(builder.values));
        this.webhook = builder.webhook;
        this.callback = builder.callback;
        this.forceRefresh = builder.forceRefresh;
        this.extra = Collections.unmodifiableMap(new LinkedHashMap<>(builder.extra));
    }

    /** I parametri del tipo, nell'ordine della specifica. */
    protected abstract List<ParamDef> definition();

    /** Valore di un parametro per nome dell'API (null se non impostato). */
    protected final Object value(String name) {
        return values.get(name);
    }

    /** URL chiamato in POST a fine ricerca con {@code { scanner_request }}, firmato nell'header Signature. */
    public String webhook() {
        return webhook;
    }

    /** URL chiamato a fine ricerca con il risultato compatto. */
    public String callback() {
        return callback;
    }

    /** true per rifare sempre la ricerca, senza riusare un risultato recente. */
    public Boolean forceRefresh() {
        return forceRefresh;
    }

    /** Parametri in piu', passati all'API cosi' come sono. */
    public Map<String, Object> extra() {
        return extra;
    }

    @Override
    public Map<String, Object> toParams() {
        Map<String, Object> out = new LinkedHashMap<>(extra);
        for (ParamDef def : definition()) {
            Object value = values.get(def.name);
            if (value == null || (value instanceof List && ((List<?>) value).isEmpty())) {
                continue;
            }
            if (value instanceof ApiValue) {
                String wire = ((ApiValue) value).value();
                value = def.wire.getOrDefault(wire, wire);
            }
            out.put(def.name, value);
        }
        if (webhook != null) {
            out.put("webhook", webhook);
        }
        if (callback != null) {
            out.put("callback", callback);
        }
        if (forceRefresh != null) {
            out.put("force_refresh", forceRefresh);
        }
        return out;
    }

    /** Copia questa richiesta in un builder: per i toBuilder() generati. */
    protected final <B extends Builder<B, ?>> B copyInto(B builder) {
        builder.values.putAll(values);
        builder.webhook = webhook;
        builder.callback = callback;
        builder.forceRefresh = forceRefresh;
        builder.extra.putAll(extra);
        return builder;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        return toParams().equals(((AbstractScanRequest) o).toParams());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), toParams());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + toParams();
    }

    /**
     * Builder comune: parametri comuni, conversioni e validazione. I builder generati aggiungono
     * un metodo per ogni parametro del tipo.
     *
     * @param <B> il builder concreto
     * @param <R> la richiesta che costruisce
     */
    public abstract static class Builder<B extends Builder<B, R>, R extends AbstractScanRequest> {
        final Map<String, Object> values = new LinkedHashMap<>();
        private final Map<String, String> conversionErrors = new LinkedHashMap<>();
        String webhook;
        String callback;
        Boolean forceRefresh;
        final Map<String, Object> extra = new LinkedHashMap<>();

        protected Builder() {
        }

        protected abstract B self();

        protected abstract R create();

        protected abstract ScanType scanType();

        protected abstract List<ParamDef> definition();

        protected List<CrossRule> crossRules() {
            return Collections.emptyList();
        }

        /** Parametri comuni che questo tipo non accetta (es. force_refresh): impostarli e' un errore in build(). */
        protected Set<String> omittedCommon() {
            return Collections.emptySet();
        }

        /** URL chiamato in POST a fine ricerca con {@code { scanner_request }}, firmato nell'header Signature. */
        public B webhook(String url) {
            this.webhook = url;
            return self();
        }

        /** URL chiamato a fine ricerca con il risultato compatto. */
        public B callback(String url) {
            this.callback = url;
            return self();
        }

        /** Rifa' sempre la ricerca, senza riusare un risultato recente. */
        public B forceRefresh(boolean forceRefresh) {
            this.forceRefresh = forceRefresh;
            return self();
        }

        /**
         * Un parametro in piu', passato all'API cosi' com'e': per un parametro nuovo che l'SDK non
         * conosce ancora. Quelli tipizzati hanno la precedenza.
         */
        public B extra(String name, Object value) {
            this.extra.put(name, value);
            return self();
        }

        /** Parametri in piu', passati all'API cosi' come sono. */
        public B extra(Map<String, ?> params) {
            this.extra.putAll(params);
            return self();
        }

        /**
         * Riempie il builder da una mappa con le chiavi dell'API (lo stile di Params.of(...)).
         * I valori si convertono (123 -> "123", "5" -> 5, "true" -> true, "ANALITICA" -> enum);
         * le chiavi sconosciute vanno in extra.
         */
        public B fromParams(Map<String, ?> params) {
            Map<String, ParamDef> defs = definition().stream().collect(Collectors.toMap(d -> d.name, d -> d, (a, b) -> a, LinkedHashMap::new));
            for (Map.Entry<String, ?> entry : params.entrySet()) {
                String key = entry.getKey();
                Object raw = entry.getValue();
                ParamDef def = defs.get(key);
                if ("webhook".equals(key)) {
                    webhook = raw == null ? null : String.valueOf(raw);
                } else if ("callback".equals(key)) {
                    callback = raw == null ? null : String.valueOf(raw);
                } else if ("force_refresh".equals(key)) {
                    forceRefresh = raw == null ? null : coerceBoolean(raw);
                } else if (def == null) {
                    extra.put(key, raw);
                } else if (raw != null) {
                    Object value = coerce(def, raw);
                    if (value == null) {
                        conversionErrors.put(key, "tipo non valido: atteso " + expected(def));
                    } else {
                        values.put(key, value);
                    }
                }
            }
            return self();
        }

        /** Imposta un parametro (null lo toglie; le liste si copiano). Usato dai builder generati. */
        protected final B set(String name, Object value) {
            conversionErrors.remove(name);
            if (value instanceof Collection) {
                value = Collections.unmodifiableList(new ArrayList<>((Collection<?>) value));
            }
            if (value == null) {
                values.remove(name);
            } else {
                values.put(name, value);
            }
            return self();
        }

        /** Imposta un enum passato come stringa ("ANALITICA" o "analitica"). Usato dai builder generati. */
        protected final <E extends Enum<E>> B setEnum(String name, Class<E> type, String raw) {
            if (raw == null) {
                return set(name, null);
            }
            E value = findEnum(type, raw, Collections.emptyMap());
            if (value == null) {
                values.remove(name);
                conversionErrors.put(name, "valore non ammesso: " + raw + " (ammessi: " + allowed(type) + ")");
                return self();
            }
            return set(name, value);
        }

        /**
         * Controlla i parametri e crea la richiesta.
         *
         * @throws InvalidRequestException con il messaggio per ogni parametro sbagliato
         */
        public R build() {
            Map<String, String> errors = new LinkedHashMap<>(conversionErrors);
            for (ParamDef def : definition()) {
                if (errors.containsKey(def.name)) {
                    continue;
                }
                Object value = values.get(def.name);
                boolean empty = isEmpty(value);
                if (empty) {
                    if (def.isRequired()) {
                        errors.put(def.name, "obbligatorio");
                    } else if (def.required.startsWith("without:")) {
                        String other = def.required.substring(8);
                        if (isEmpty(values.get(other))) {
                            errors.put(def.name, "obbligatorio se manca " + other);
                        }
                    } else if (def.required.startsWith("with:")) {
                        String other = def.required.substring(5);
                        if (!isEmpty(values.get(other))) {
                            errors.put(def.name, "obbligatorio con " + other);
                        }
                    }
                    continue;
                }
                String error = null;
                if (value instanceof List) {
                    List<?> list = (List<?>) value;
                    if (def.maxItems != null && list.size() > def.maxItems) {
                        error = "al massimo " + def.maxItems + " elementi (sono " + list.size() + ")";
                    }
                    for (int i = 0; i < list.size() && error == null; i++) {
                        Object item = list.get(i);
                        String itemError = item == null ? "vuoto" : checkValue(def, item);
                        if (itemError != null) {
                            error = "elemento " + (i + 1) + (item == null ? "" : " (" + item + ")") + ": " + itemError;
                        }
                    }
                } else {
                    error = checkValue(def, value);
                }
                if (error != null) {
                    errors.put(def.name, error);
                }
            }
            for (String common : omittedCommon()) {
                if ("force_refresh".equals(common) && forceRefresh != null) {
                    errors.put(common, "non previsto per " + scanType().value());
                }
            }
            for (CrossRule rule : crossRules()) {
                boolean applies = rule.when.entrySet().stream().allMatch(e -> e.getValue().equals(wireOf(values.get(e.getKey()))));
                if (!applies) {
                    continue;
                }
                rule.forbid.forEach((field, forbidden) -> {
                    if (forbidden.contains(wireOf(values.get(field))) && !errors.containsKey(field)) {
                        errors.put(field, rule.message);
                    }
                });
            }
            if (!errors.isEmpty()) {
                throw new InvalidRequestException(scanType().value(), errors);
            }
            return create();
        }

        private static boolean isEmpty(Object value) {
            return value == null || (value instanceof String && ((String) value).isEmpty())
                    || (value instanceof List && ((List<?>) value).isEmpty());
        }

        /** Controlla un valore scalare (o un elemento di una lista): null se va bene. */
        private static String checkValue(ParamDef def, Object value) {
            if (value instanceof String) {
                String s = (String) value;
                int length = s.codePointCount(0, s.length());
                if (def.regex != null && !def.regex.matcher(s).find()) {
                    return def.hint == null ? "formato non valido" : def.hint;
                } else if (def.maxLength != null && length > def.maxLength) {
                    return "al massimo " + def.maxLength + " caratteri";
                } else if (def.minLength != null && length < def.minLength) {
                    return "almeno " + def.minLength + " caratteri";
                } else if (s.isEmpty()) {
                    return "vuoto";
                }
            } else if (value instanceof Integer || value instanceof BigDecimal) {
                BigDecimal n = value instanceof Integer ? BigDecimal.valueOf((Integer) value) : (BigDecimal) value;
                if ((def.min != null && n.compareTo(def.min) < 0) || (def.max != null && n.compareTo(def.max) > 0)) {
                    return "da " + (def.min == null ? "-" : def.min.toPlainString()) + " a " + (def.max == null ? "-" : def.max.toPlainString());
                }
            }
            return null;
        }

        private static String expected(ParamDef def) {
            switch (def.kind) {
                case ENUM:
                    return "uno dei valori ammessi";
                case NUMBER:
                    return "numero";
                case LIST:
                    return "lista di " + (def.items == Kind.INTEGER ? "interi" : "stringhe");
                default:
                    return def.kind.name().toLowerCase(Locale.ROOT);
            }
        }

        private static String wireOf(Object value) {
            return value instanceof ApiValue ? ((ApiValue) value).value() : (value == null ? null : String.valueOf(value));
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static Object coerce(ParamDef def, Object raw) {
            return coerce(def, def.kind, raw);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static Object coerce(ParamDef def, Kind kind, Object raw) {
            switch (kind) {
                case STRING:
                    return raw instanceof String ? raw : (raw instanceof Number ? String.valueOf(raw) : null);
                case INTEGER:
                    if (raw instanceof Integer || raw instanceof Long || raw instanceof Short) {
                        return ((Number) raw).intValue();
                    }
                    return raw instanceof String && ((String) raw).matches("\\d{1,9}") ? Integer.valueOf((String) raw) : null;
                case NUMBER:
                    return coerceNumber(raw);
                case LIST:
                    Collection<?> items = raw instanceof Collection ? (Collection<?>) raw
                            : raw instanceof Object[] ? Arrays.asList((Object[]) raw) : null;
                    if (items == null || def.items == Kind.LIST) {
                        return null;
                    }
                    List<Object> out = new ArrayList<>();
                    for (Object item : items) {
                        Object value = item == null ? null : coerce(def, def.items, item);
                        if (value == null) {
                            return null;
                        }
                        out.add(value);
                    }
                    return Collections.unmodifiableList(out);
                case BOOLEAN:
                    return coerceBoolean(raw);
                case ENUM:
                    if (def.enumType.isInstance(raw)) {
                        return raw;
                    }
                    return raw instanceof String ? findEnum((Class) def.enumType, (String) raw, def.wire) : null;
                default:
                    return null;
            }
        }

        /** 5, 5.5, "5.5" o "5,5" -> BigDecimal; il resto null. */
        private static BigDecimal coerceNumber(Object raw) {
            if (raw instanceof BigDecimal) {
                return (BigDecimal) raw;
            }
            if (raw instanceof Integer || raw instanceof Long || raw instanceof Short) {
                return BigDecimal.valueOf(((Number) raw).longValue());
            }
            if (raw instanceof Double || raw instanceof Float) {
                double d = ((Number) raw).doubleValue();
                return Double.isFinite(d) ? BigDecimal.valueOf(d) : null;
            }
            if (raw instanceof String && ((String) raw).trim().matches("-?\\d{1,15}([.,]\\d{1,10})?")) {
                return new BigDecimal(((String) raw).trim().replace(',', '.'));
            }
            return null;
        }

        private static Boolean coerceBoolean(Object raw) {
            if (raw instanceof Boolean) {
                return (Boolean) raw;
            }
            String s = String.valueOf(raw);
            if (Arrays.asList("1", "true").contains(s)) {
                return Boolean.TRUE;
            }
            return Arrays.asList("0", "false").contains(s) ? Boolean.FALSE : null;
        }

        private static <E extends Enum<E>> E findEnum(Class<E> type, String raw, Map<String, String> wire) {
            String value = raw;
            for (Map.Entry<String, String> w : wire.entrySet()) {
                if (w.getValue().equals(raw)) {
                    value = w.getKey();
                }
            }
            for (E constant : type.getEnumConstants()) {
                if (constant instanceof ApiValue && ((ApiValue) constant).value().equalsIgnoreCase(value)) {
                    return constant;
                }
            }
            return null;
        }

        private static String allowed(Class<? extends Enum<?>> type) {
            List<String> out = new ArrayList<>();
            for (Enum<?> constant : type.getEnumConstants()) {
                out.add(constant instanceof ApiValue ? ((ApiValue) constant).value() : constant.name());
            }
            return String.join(", ", out);
        }
    }
}
