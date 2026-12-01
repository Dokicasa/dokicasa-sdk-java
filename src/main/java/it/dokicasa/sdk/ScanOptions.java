package it.dokicasa.sdk;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Opzioni di {@code create}, {@code run} e {@code wait} (immutabili). Ogni metodo usa solo
 * quelle che lo riguardano:
 *
 * <table>
 *   <caption>Opzioni</caption>
 *   <tr><th>Opzione</th><th>Default</th><th>Usata da</th></tr>
 *   <tr><td>query, headers</td><td>-</td><td>create, run</td></tr>
 *   <tr><td>checkHealth</td><td>false</td><td>create, run: controlla Sister prima di lanciare</td></tr>
 *   <tr><td>cancellation</td><td>-</td><td>tutti</td></tr>
 *   <tr><td>timeout</td><td>15 minuti</td><td>wait, run</td></tr>
 *   <tr><td>onProgress / onProgressWhile</td><td>-</td><td>wait, run</td></tr>
 *   <tr><td>throwOnFailure</td><td>true</td><td>wait, run</td></tr>
 *   <tr><td>maxConsecutiveErrors</td><td>5</td><td>wait, run</td></tr>
 *   <tr><td>waitForOwners</td><td>true</td><td>wait, run (ricerche con with_owners)</td></tr>
 * </table>
 */
public final class ScanOptions {
    /** Attesa massima di default: 15 minuti. */
    public static final Duration DEFAULT_WAIT_TIMEOUT = Duration.ofMinutes(15);

    private static final ScanOptions DEFAULTS = builder().build();

    private final Map<String, Object> query;
    private final Map<String, String> headers;
    private final boolean checkHealth;
    private final CancellationToken cancellation;
    private final Duration timeout;
    private final Predicate<ProgressEvent> onProgress;
    private final boolean throwOnFailure;
    private final int maxConsecutiveErrors;
    private final boolean waitForOwners;

    private ScanOptions(Builder b) {
        this.query = b.query == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(b.query));
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(b.headers));
        this.checkHealth = b.checkHealth;
        this.cancellation = b.cancellation;
        this.timeout = b.timeout;
        this.onProgress = b.onProgress;
        this.throwOnFailure = b.throwOnFailure;
        this.maxConsecutiveErrors = b.maxConsecutiveErrors;
        this.waitForOwners = b.waitForOwners;
    }

    public static ScanOptions defaults() {
        return DEFAULTS;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Copia modificabile. */
    public Builder toBuilder() {
        Builder b = new Builder();
        b.query = query == null ? null : new LinkedHashMap<>(query);
        b.headers.putAll(headers);
        b.checkHealth = checkHealth;
        b.cancellation = cancellation;
        b.timeout = timeout;
        b.onProgress = onProgress;
        b.throwOnFailure = throwOnFailure;
        b.maxConsecutiveErrors = maxConsecutiveErrors;
        b.waitForOwners = waitForOwners;
        return b;
    }

    public Map<String, Object> query() {
        return query;
    }

    public Map<String, String> headers() {
        return headers;
    }

    public boolean checkHealth() {
        return checkHealth;
    }

    public CancellationToken cancellation() {
        return cancellation;
    }

    public Duration timeout() {
        return timeout;
    }

    /** Callback di avanzamento (restituisce false per annullare l'attesa), o null. */
    public Predicate<ProgressEvent> onProgress() {
        return onProgress;
    }

    public boolean throwOnFailure() {
        return throwOnFailure;
    }

    public int maxConsecutiveErrors() {
        return maxConsecutiveErrors;
    }

    public boolean waitForOwners() {
        return waitForOwners;
    }

    /** Costruttore di {@link ScanOptions}. */
    public static final class Builder {
        private Map<String, Object> query;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private boolean checkHealth;
        private CancellationToken cancellation;
        private Duration timeout = DEFAULT_WAIT_TIMEOUT;
        private Predicate<ProgressEvent> onProgress;
        private boolean throwOnFailure = true;
        private int maxConsecutiveErrors = 5;
        private boolean waitForOwners = true;

        private Builder() {
        }

        /** Parametri in query string per la create. */
        public Builder query(Map<String, ?> query) {
            this.query = query == null ? null : new LinkedHashMap<>(query);
            return this;
        }

        /** Header aggiunti alla create. */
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

        /**
         * Controlla lo stato di Sister prima di lanciare: se e' fermo lancia
         * ServiceUnavailableException senza creare la ricerca (e senza spendere).
         */
        public Builder checkHealth(boolean checkHealth) {
            this.checkHealth = checkHealth;
            return this;
        }

        /** Token di annullamento: controllato prima di ogni chiamata e durante le pause. */
        public Builder cancellation(CancellationToken cancellation) {
            this.cancellation = cancellation;
            return this;
        }

        /** Attesa massima (default 15 minuti); poi TimeoutException. La ricerca continua lato server. */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout == null ? DEFAULT_WAIT_TIMEOUT : timeout;
            return this;
        }

        /** Attesa massima in millisecondi. */
        public Builder timeoutMs(long timeoutMs) {
            return timeout(Duration.ofMillis(timeoutMs));
        }

        /** Riceve l'avanzamento solo quando cambia. */
        public Builder onProgress(Consumer<ProgressEvent> onProgress) {
            this.onProgress = onProgress == null ? null : event -> {
                onProgress.accept(event);
                return true;
            };
            return this;
        }

        /** Come onProgress, ma se la callback restituisce false l'attesa si annulla (AbortException). */
        public Builder onProgressWhile(Predicate<ProgressEvent> onProgress) {
            this.onProgress = onProgress;
            return this;
        }

        /** true (default): ERROR/CANCELLED lanciano ScanFailedException; false: restituisce la richiesta. */
        public Builder throwOnFailure(boolean throwOnFailure) {
            this.throwOnFailure = throwOnFailure;
            return this;
        }

        /** Errori di rete/5xx tollerati di fila (default 5). Un 4xx definitivo chiude subito. */
        public Builder maxConsecutiveErrors(int maxConsecutiveErrors) {
            this.maxConsecutiveErrors = Math.max(1, maxConsecutiveErrors);
            return this;
        }

        /** Ricerche con with_owners: aspetta anche i proprietari (default true). */
        public Builder waitForOwners(boolean waitForOwners) {
            this.waitForOwners = waitForOwners;
            return this;
        }

        public ScanOptions build() {
            return new ScanOptions(this);
        }
    }
}
