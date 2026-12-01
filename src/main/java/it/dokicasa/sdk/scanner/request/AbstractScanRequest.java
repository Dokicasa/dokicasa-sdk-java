package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ApiValue;
import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.exception.InvalidRequestException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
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
    protected enum Kind { STRING, INTEGER, BOOLEAN, ENUM }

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
        final Integer minLength;
        final Integer maxLength;
        final Integer min;
        final Integer max;

        private ParamDef(String name, Kind kind, String required, Class<? extends Enum<?>> enumType, Map<String, String> wire,
                         String regex, String hint, Integer minLength, Integer maxLength, Integer min, Integer max) {
            this.name = name;
            this.kind = kind;
            this.required = required;
            this.enumType = enumType;
            this.wire = wire == null ? Collections.emptyMap() : wire;
            this.regex = regex == null ? null : Pattern.compile(regex);
            this.hint = hint;
            this.minLength = minLength;
            this.maxLength = maxLength;
            this.min = min;
            this.max = max;
        }

        /** Usato dal codice generato. */
        protected static ParamDef of(String name, Kind kind, String required, Class<? extends Enum<?>> enumType, Map<String, String> wire,
                                     String regex, String hint, Integer minLength, Integer maxLength, Integer min, Integer max) {
            return new ParamDef(name, kind, required, enumType, wire, regex, hint, minLength, maxLength, min, max);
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
            if (value == null) {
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
                        conversionErrors.put(key, "tipo non valido: atteso " + (def.kind == Kind.ENUM ? "uno dei valori ammessi" : def.kind.name().toLowerCase(Locale.ROOT)));
                    } else {
                        values.put(key, value);
                    }
                }
            }
            return self();
        }

        /** Imposta un parametro (null lo toglie). Usato dai builder generati. */
        protected final B set(String name, Object value) {
            conversionErrors.remove(name);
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
                boolean empty = value == null || (value instanceof String && ((String) value).isEmpty());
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
                if (value instanceof String) {
                    String s = (String) value;
                    int length = s.codePointCount(0, s.length());
                    if (def.regex != null && !def.regex.matcher(s).find()) {
                        errors.put(def.name, def.hint == null ? "formato non valido" : def.hint);
                    } else if (def.maxLength != null && length > def.maxLength) {
                        errors.put(def.name, "al massimo " + def.maxLength + " caratteri");
                    } else if (def.minLength != null && length < def.minLength) {
                        errors.put(def.name, "almeno " + def.minLength + " caratteri");
                    }
                } else if (value instanceof Integer) {
                    int n = (Integer) value;
                    if ((def.min != null && n < def.min) || (def.max != null && n > def.max)) {
                        errors.put(def.name, "da " + (def.min == null ? "-" : def.min) + " a " + (def.max == null ? "-" : def.max));
                    }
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
            return value == null || (value instanceof String && ((String) value).isEmpty());
        }

        private static String wireOf(Object value) {
            return value instanceof ApiValue ? ((ApiValue) value).value() : (value == null ? null : String.valueOf(value));
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        private static Object coerce(ParamDef def, Object raw) {
            switch (def.kind) {
                case STRING:
                    return raw instanceof String ? raw : (raw instanceof Number ? String.valueOf(raw) : null);
                case INTEGER:
                    if (raw instanceof Integer || raw instanceof Long || raw instanceof Short) {
                        return ((Number) raw).intValue();
                    }
                    return raw instanceof String && ((String) raw).matches("\\d{1,9}") ? Integer.valueOf((String) raw) : null;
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
