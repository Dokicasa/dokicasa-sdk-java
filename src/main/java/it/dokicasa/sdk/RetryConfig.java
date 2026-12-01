package it.dokicasa.sdk;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Ritentativi automatici: solo sulle letture (GET, HEAD) di default, perche' una ricerca costa
 * crediti. Si ritenta su rete giu', timeout e sugli stati {@link #statuses()}, rispettando
 * Retry-After (al massimo {@code maxDelayMs} x 6).
 */
public final class RetryConfig {
    private static final RetryConfig DISABLED = new RetryConfig(false, 0, 0, 0, Collections.emptySet(), Collections.emptySet());

    private final boolean enabled;
    private final int maxRetries;
    private final long baseDelayMs;
    private final long maxDelayMs;
    private final Set<String> methods;
    private final Set<Integer> statuses;

    private RetryConfig(boolean enabled, int maxRetries, long baseDelayMs, long maxDelayMs, Set<String> methods, Set<Integer> statuses) {
        this.enabled = enabled;
        this.maxRetries = maxRetries;
        this.baseDelayMs = baseDelayMs;
        this.maxDelayMs = maxDelayMs;
        this.methods = methods;
        this.statuses = statuses;
    }

    /** Valori di default: 3 ritentativi, da 500 ms a 10 s, GET e HEAD, 408/425/429/500/502/503/504. */
    public static RetryConfig defaults() {
        return builder().build();
    }

    /** Nessun ritentativo automatico. */
    public static RetryConfig disabled() {
        return DISABLED;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean enabled() {
        return enabled;
    }

    public int maxRetries() {
        return maxRetries;
    }

    public long baseDelayMs() {
        return baseDelayMs;
    }

    public long maxDelayMs() {
        return maxDelayMs;
    }

    /** Metodi HTTP ritentati (in maiuscolo). */
    public Set<String> methods() {
        return methods;
    }

    /** Stati HTTP considerati passeggeri. */
    public Set<Integer> statuses() {
        return statuses;
    }

    /** Costruttore di {@link RetryConfig}. */
    public static final class Builder {
        private int maxRetries = 3;
        private long baseDelayMs = 500;
        private long maxDelayMs = 10_000;
        private Set<String> methods = new LinkedHashSet<>(Arrays.asList("GET", "HEAD"));
        private Set<Integer> statuses = new LinkedHashSet<>(Arrays.asList(408, 425, 429, 500, 502, 503, 504));

        private Builder() {
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = Math.max(0, maxRetries);
            return this;
        }

        public Builder baseDelayMs(long baseDelayMs) {
            this.baseDelayMs = Math.max(0, baseDelayMs);
            return this;
        }

        public Builder maxDelayMs(long maxDelayMs) {
            this.maxDelayMs = Math.max(0, maxDelayMs);
            return this;
        }

        public Builder methods(String... methods) {
            return methods(Arrays.asList(methods));
        }

        public Builder methods(Collection<String> methods) {
            Set<String> set = new LinkedHashSet<>();
            for (String m : methods) {
                set.add(m.toUpperCase(Locale.ROOT));
            }
            this.methods = set;
            return this;
        }

        public Builder statuses(Integer... statuses) {
            return statuses(Arrays.asList(statuses));
        }

        public Builder statuses(Collection<Integer> statuses) {
            this.statuses = new LinkedHashSet<>(statuses);
            return this;
        }

        public RetryConfig build() {
            return new RetryConfig(true, maxRetries, baseDelayMs, maxDelayMs,
                    Collections.unmodifiableSet(new LinkedHashSet<>(methods)),
                    Collections.unmodifiableSet(new LinkedHashSet<>(statuses)));
        }
    }
}
