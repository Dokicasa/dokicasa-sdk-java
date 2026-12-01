package it.dokicasa.sdk;

import it.dokicasa.sdk.http.HttpTransport;

import java.time.Duration;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Configurazione risolta del client (valori di default applicati), immutabile.
 * Si ottiene con {@link DokicasaClient#config()}.
 */
public final class ClientConfig {
    private final String baseUrl;
    private final Duration timeout;
    private final RetryConfig retry;
    private final PollingConfig polling;
    private final Map<String, String> headers;
    private final HttpTransport transport;
    private final DokicasaLogger logger;
    private final Supplier<String> tokenSupplier;
    private final Set<String> trustedHosts;
    private final Sleeper sleeper;
    private final LongSupplier clock;
    private final Function<RequestInfo, Map<String, String>> onRequest;
    private final Consumer<ResponseInfo> onResponse;

    ClientConfig(String baseUrl, Duration timeout, RetryConfig retry, PollingConfig polling, Map<String, String> headers,
                 HttpTransport transport, DokicasaLogger logger, Supplier<String> tokenSupplier, List<String> trustedHosts,
                 Sleeper sleeper, LongSupplier clock, Function<RequestInfo, Map<String, String>> onRequest,
                 Consumer<ResponseInfo> onResponse) {
        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.retry = retry;
        this.polling = polling;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
        this.transport = transport;
        this.logger = logger;
        this.tokenSupplier = tokenSupplier;
        this.trustedHosts = Collections.unmodifiableSet(new LinkedHashSet<>(trustedHosts));
        this.sleeper = sleeper;
        this.clock = clock;
        this.onRequest = onRequest;
        this.onResponse = onResponse;
    }

    /** URL dell'API senza barra finale. */
    public String baseUrl() {
        return baseUrl;
    }

    /** Timeout di ogni chiamata HTTP. */
    public Duration timeout() {
        return timeout;
    }

    public RetryConfig retry() {
        return retry;
    }

    public PollingConfig polling() {
        return polling;
    }

    /** Header fissi aggiunti a ogni chiamata (compreso quello dell'utente per conto del quale si chiama). */
    public Map<String, String> headers() {
        return headers;
    }

    public HttpTransport transport() {
        return transport;
    }

    public DokicasaLogger logger() {
        return logger;
    }

    /** Fornitore del token, chiamato a ogni richiesta (null = nessun Authorization). */
    public Supplier<String> tokenSupplier() {
        return tokenSupplier;
    }

    /** Host (in minuscolo) che ricevono la API key sugli URL assoluti, compreso quello del baseUrl. */
    public Set<String> trustedHosts() {
        return trustedHosts;
    }

    public Sleeper sleeper() {
        return sleeper;
    }

    /** Orologio monotono in millisecondi. */
    public LongSupplier clock() {
        return clock;
    }

    public Function<RequestInfo, Map<String, String>> onRequest() {
        return onRequest;
    }

    public Consumer<ResponseInfo> onResponse() {
        return onResponse;
    }
}
