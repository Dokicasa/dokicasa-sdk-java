package it.dokicasa.sdk;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Opzioni di una singola chiamata (immutabili):
 * <ul>
 *   <li>{@code query}: parametri in query string (stile Laravel);</li>
 *   <li>{@code headers}: header aggiunti;</li>
 *   <li>{@code retry}: forza (true) o vieta (false) i ritentativi; null = regola del client;</li>
 *   <li>{@code cancellation}: annulla prima di ogni tentativo e durante le pause.</li>
 * </ul>
 */
public final class RequestOptions {
    private static final RequestOptions NONE = builder().build();

    private final Map<String, Object> query;
    private final Map<String, String> headers;
    private final Boolean retry;
    private final CancellationToken cancellation;

    private RequestOptions(Builder b) {
        this.query = b.query == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(b.query));
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(b.headers));
        this.retry = b.retry;
        this.cancellation = b.cancellation;
    }

    /** Nessuna opzione. */
    public static RequestOptions none() {
        return NONE;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Solo il token di annullamento. */
    public static RequestOptions cancellable(CancellationToken cancellation) {
        return builder().cancellation(cancellation).build();
    }

    /** Copia modificabile. */
    public Builder toBuilder() {
        Builder b = new Builder();
        b.query = query == null ? null : new LinkedHashMap<>(query);
        b.headers.putAll(headers);
        b.retry = retry;
        b.cancellation = cancellation;
        return b;
    }

    /** Query string, o null. */
    public Map<String, Object> query() {
        return query;
    }

    public Map<String, String> headers() {
        return headers;
    }

    /** true/false per forzare o vietare i ritentativi, null per la regola del client. */
    public Boolean retry() {
        return retry;
    }

    public CancellationToken cancellation() {
        return cancellation;
    }

    /** Costruttore di {@link RequestOptions}. */
    public static final class Builder {
        private Map<String, Object> query;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private Boolean retry;
        private CancellationToken cancellation;

        private Builder() {
        }

        public Builder query(Map<String, ?> query) {
            this.query = query == null ? null : new LinkedHashMap<>(query);
            return this;
        }

        public Builder header(String name, String value) {
            this.headers.put(name, value);
            return this;
        }

        public Builder headers(Map<String, String> headers) {
            if (headers != null) {
                this.headers.putAll(headers);
            }
            return this;
        }

        public Builder retry(Boolean retry) {
            this.retry = retry;
            return this;
        }

        public Builder cancellation(CancellationToken cancellation) {
            this.cancellation = cancellation;
            return this;
        }

        public RequestOptions build() {
            return new RequestOptions(this);
        }
    }
}
