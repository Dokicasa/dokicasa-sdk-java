package it.dokicasa.sdk;

/**
 * Polling delle attese: si parte da {@code intervalMs} e si moltiplica per {@code backoffFactor}
 * fino a {@code maxIntervalMs}. Default: da 2 a 15 secondi, x 1.5.
 */
public final class PollingConfig {
    private final long intervalMs;
    private final long maxIntervalMs;
    private final double backoffFactor;

    private PollingConfig(long intervalMs, long maxIntervalMs, double backoffFactor) {
        this.intervalMs = intervalMs;
        this.maxIntervalMs = maxIntervalMs;
        this.backoffFactor = backoffFactor;
    }

    public static PollingConfig defaults() {
        return builder().build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public long intervalMs() {
        return intervalMs;
    }

    public long maxIntervalMs() {
        return maxIntervalMs;
    }

    public double backoffFactor() {
        return backoffFactor;
    }

    /** Costruttore di {@link PollingConfig}. */
    public static final class Builder {
        private long intervalMs = 2_000;
        private long maxIntervalMs = 15_000;
        private double backoffFactor = 1.5;

        private Builder() {
        }

        public Builder intervalMs(long intervalMs) {
            this.intervalMs = Math.max(1, intervalMs);
            return this;
        }

        public Builder maxIntervalMs(long maxIntervalMs) {
            this.maxIntervalMs = Math.max(1, maxIntervalMs);
            return this;
        }

        public Builder backoffFactor(double backoffFactor) {
            this.backoffFactor = Math.max(1.0, backoffFactor);
            return this;
        }

        public PollingConfig build() {
            return new PollingConfig(intervalMs, maxIntervalMs, backoffFactor);
        }
    }
}
