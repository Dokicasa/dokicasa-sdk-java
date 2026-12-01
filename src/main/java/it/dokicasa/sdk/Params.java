package it.dokicasa.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mappa ordinata per i parametri dell'API, comoda da scrivere:
 *
 * <pre>{@code
 * Params p = Params.of("comune", "Roma", "provincia", "RM").with("foglio", "123");
 * }</pre>
 *
 * Accetta anche valori null (es. {@code webhook_url} da azzerare). Le chiavi sono quelle dell'API.
 */
public final class Params extends LinkedHashMap<String, Object> {
    private static final long serialVersionUID = 1L;

    public Params() {
        super();
    }

    public Params(Map<String, ?> other) {
        super(other);
    }

    /**
     * Parametri da coppie chiave/valore.
     *
     * @throws IllegalArgumentException con un numero dispari di argomenti o chiavi non stringa
     */
    public static Params of(Object... keysAndValues) {
        if (keysAndValues.length % 2 != 0) {
            throw new IllegalArgumentException("Servono coppie chiave, valore");
        }
        Params p = new Params();
        for (int i = 0; i < keysAndValues.length; i += 2) {
            if (!(keysAndValues[i] instanceof String)) {
                throw new IllegalArgumentException("Le chiavi devono essere stringhe");
            }
            p.put((String) keysAndValues[i], keysAndValues[i + 1]);
        }
        return p;
    }

    /** Aggiunge (o sostituisce) una chiave e restituisce la stessa mappa. */
    public Params with(String key, Object value) {
        put(key, value);
        return this;
    }

    /** Copia con le chiavi di {@code other} aggiunte (o sostituite). */
    public Params merge(Map<String, ?> other) {
        Params copy = new Params(this);
        if (other != null) {
            copy.putAll(other);
        }
        return copy;
    }
}
