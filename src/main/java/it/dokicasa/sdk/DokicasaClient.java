package it.dokicasa.sdk;

import it.dokicasa.sdk.exception.ConfigurationException;
import it.dokicasa.sdk.http.DokicasaHttp;
import it.dokicasa.sdk.http.HttpTransport;
import it.dokicasa.sdk.http.JdkHttpTransport;
import it.dokicasa.sdk.resource.AccountResource;
import it.dokicasa.sdk.resource.CensusResource;
import it.dokicasa.sdk.resource.MonitoringsResource;
import it.dokicasa.sdk.resource.ScannerResource;
import it.dokicasa.sdk.resource.SystemResource;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Client DokiCasa del Market Scanner. Immutabile e thread-safe: se ne crea uno e lo si
 * condivide (es. come bean singleton).
 *
 * <pre>{@code
 * DokicasaClient dk = DokicasaClient.builder()
 *         .apiKey(System.getenv("DOKICASA_API_KEY"))
 *         .environment(Environment.SANDBOX)
 *         .build();
 * JsonNode visura = dk.scanner().run(ScanType.VISURA_CATASTO, params,
 *         ScanOptions.builder().onProgress(p -> System.out.println(p.percentage())).build());
 * dk.scanner().downloadDocument(visura, Path.of("visura.pdf"));
 * }</pre>
 *
 * <p>Il client non tiene risorse da chiudere: il trasporto di default usa un
 * {@code java.net.http.HttpClient} condiviso, che si libera da solo.
 */
public final class DokicasaClient {
    /** Versione dell'SDK (nello User-Agent: dokicasa-java/VERSION). */
    public static final String VERSION = "0.2.2";

    /** Timeout di default di ogni chiamata HTTP: 60 secondi. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(60);

    private final Builder options;
    private final ClientConfig config;
    private final DokicasaHttp http;
    private final ScannerResource scanner;
    private final CensusResource census;
    private final MonitoringsResource monitorings;
    private final AccountResource account;
    private final SystemResource system;

    private DokicasaClient(Builder options) {
        this.options = options.copy();
        this.config = this.options.resolve();
        // il trasporto creato qui si riusa nelle copie fatte con as()
        this.options.transport = this.config.transport();
        this.http = new DokicasaHttp(config);
        this.scanner = new ScannerResource(http, config);
        this.census = new CensusResource(http, scanner);
        this.monitorings = new MonitoringsResource(http);
        this.account = new AccountResource(http);
        this.system = new SystemResource(http);
    }

    /** Nuovo costruttore di configurazione. */
    public static Builder builder() {
        return new Builder();
    }

    /** Client con la API key presa da DOKICASA_API_KEY e l'ambiente di produzione. */
    public static DokicasaClient create() {
        return builder().build();
    }

    /** Client con la API key indicata e l'ambiente di produzione. */
    public static DokicasaClient create(String apiKey) {
        return builder().apiKey(apiKey).build();
    }

    /**
     * Copia del client che chiama per conto di un utente (partner SSO, header X-Dokicasa-User).
     * Stesse opzioni e stesso trasporto HTTP; il client originale non cambia.
     *
     * <pre>{@code
     * DokicasaClient agente = dk.as("wikicasa:98765");   // oppure ActingUser.of("wikicasa", 98765)
     * agente.account().wallet();
     * }</pre>
     */
    public DokicasaClient as(String user) {
        Builder copy = options.copy();
        copy.actingUser = ActingUser.format(user);
        return new DokicasaClient(copy);
    }

    /** Come {@link #as(String)} da una mappa {@code {source, id}} o {@code {email}}. */
    public DokicasaClient as(Map<String, ?> user) {
        return as(ActingUser.format(user));
    }

    /** Ricerche del Market Scanner. */
    public ScannerResource scanner() {
        return scanner;
    }

    /** Censimenti di zona. */
    public CensusResource census() {
        return census;
    }

    /** Monitoraggi di immobili e soggetti. */
    public MonitoringsResource monitorings() {
        return monitorings;
    }

    /** Wallet, movimenti, crediti. */
    public AccountResource account() {
        return account;
    }

    /** Stato del servizio e catalogo prezzi. */
    public SystemResource system() {
        return system;
    }

    /** Client HTTP di basso livello, per endpoint non ancora coperti dalle risorse. */
    public DokicasaHttp http() {
        return http;
    }

    /** Configurazione risolta (valori di default applicati). */
    public ClientConfig config() {
        return config;
    }

    /**
     * Costruttore della configurazione del client. Di solito basta la API key; ogni altro valore
     * ha un default.
     */
    public static final class Builder {
        private String apiKey;
        private Supplier<String> tokenSupplier;
        private Environment environment;
        private String environmentName;
        private String baseUrl;
        private Duration timeout = DEFAULT_TIMEOUT;
        private RetryConfig retry = RetryConfig.defaults();
        private PollingConfig polling = PollingConfig.defaults();
        private final Map<String, String> headers = new LinkedHashMap<>();
        private String actingUser;
        private String actingUserHeader = ActingUser.DEFAULT_HEADER;
        private HttpTransport transport;
        private DokicasaLogger logger = DokicasaLogger.NONE;
        private Function<RequestInfo, Map<String, String>> onRequest;
        private Consumer<ResponseInfo> onResponse;
        private final List<String> trustedHosts = new ArrayList<>();
        private Sleeper sleeper = Sleeper.SYSTEM;
        private LongSupplier clock = () -> System.nanoTime() / 1_000_000L;
        private Function<String, String> envReader = name -> {
            String value = System.getenv(name);
            return value != null && !value.isEmpty() ? value : System.getProperty(name);
        };

        private Builder() {
        }

        /** API key (se manca e non c'e' tokenSupplier, si legge DOKICASA_API_KEY). */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Fornitore del token, chiamato a ogni richiesta (chiavi rinnovabili). Se restituisce null
         * o "" la chiamata parte senza Authorization.
         */
        public Builder tokenSupplier(Supplier<String> tokenSupplier) {
            this.tokenSupplier = tokenSupplier;
            return this;
        }

        /** Ambiente (default PRODUCTION). */
        public Builder environment(Environment environment) {
            this.environment = environment;
            this.environmentName = null;
            return this;
        }

        /** Ambiente per nome: "production" o "sandbox" (ConfigurationException altrimenti). */
        public Builder environment(String environment) {
            this.environmentName = environment;
            this.environment = null;
            return this;
        }

        /** URL dell'API: sovrascrive l'ambiente (es. un tuo proxy). */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /** Timeout di ogni chiamata HTTP (default 60 secondi). */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout == null ? DEFAULT_TIMEOUT : timeout;
            return this;
        }

        /** Ritentativi sulle letture (default {@link RetryConfig#defaults()}). */
        public Builder retry(RetryConfig retry) {
            this.retry = retry == null ? RetryConfig.disabled() : retry;
            return this;
        }

        /** Nessun ritentativo automatico. */
        public Builder disableRetry() {
            this.retry = RetryConfig.disabled();
            return this;
        }

        /** Polling delle attese (default da 2 a 15 secondi, x 1.5). */
        public Builder polling(PollingConfig polling) {
            this.polling = polling == null ? PollingConfig.defaults() : polling;
            return this;
        }

        /** Header fisso aggiunto a ogni chiamata. */
        public Builder header(String name, String value) {
            this.headers.put(name, value);
            return this;
        }

        /** Header fissi aggiunti a ogni chiamata. */
        public Builder headers(Map<String, String> headers) {
            if (headers != null) {
                this.headers.putAll(headers);
            }
            return this;
        }

        /** Partner SSO: chiama per conto di questo utente (es. "wikicasa:98765"). */
        public Builder actingUser(String user) {
            this.actingUser = user == null ? null : ActingUser.format(user);
            return this;
        }

        /** Partner SSO: utente da {@code {source, id}} o {@code {email}}. */
        public Builder actingUser(Map<String, ?> user) {
            this.actingUser = user == null ? null : ActingUser.format(user);
            return this;
        }

        /** Nome dell'header dell'utente (default X-Dokicasa-User). */
        public Builder actingUserHeader(String header) {
            this.actingUserHeader = header == null ? ActingUser.DEFAULT_HEADER : header;
            return this;
        }

        /** Trasporto HTTP (default {@link JdkHttpTransport} con il timeout configurato). */
        public Builder transport(HttpTransport transport) {
            this.transport = transport;
            return this;
        }

        /** Log dei ritentativi e degli errori passeggeri (default nessun log). */
        public Builder logger(DokicasaLogger logger) {
            this.logger = logger == null ? DokicasaLogger.NONE : logger;
            return this;
        }

        /**
         * Hook prima di ogni tentativo: riceve metodo, URL, tentativo e header (Authorization
         * oscurata) e puo' restituire header da aggiungere (o null).
         */
        public Builder onRequest(Function<RequestInfo, Map<String, String>> onRequest) {
            this.onRequest = onRequest;
            return this;
        }

        /** Hook dopo ogni tentativo: stato, durata, eventuale errore di rete. */
        public Builder onResponse(Consumer<ResponseInfo> onResponse) {
            this.onResponse = onResponse;
            return this;
        }

        /**
         * Host extra a cui mandare la API key sugli URL assoluti (oltre a quello del baseUrl e a
         * *.dokicasa.it in https).
         */
        public Builder trustedHosts(Collection<String> hosts) {
            if (hosts != null) {
                this.trustedHosts.addAll(hosts);
            }
            return this;
        }

        /** Un host extra fidato. */
        public Builder trustedHost(String host) {
            if (host != null) {
                this.trustedHosts.add(host);
            }
            return this;
        }

        /** Pause tra tentativi e controlli (per i test; default Thread.sleep). */
        public Builder sleeper(Sleeper sleeper) {
            this.sleeper = sleeper == null ? Sleeper.SYSTEM : sleeper;
            return this;
        }

        /** Orologio monotono in millisecondi (per i test; default System.nanoTime). */
        public Builder clock(LongSupplier clock) {
            if (clock != null) {
                this.clock = clock;
            }
            return this;
        }

        /** Lettura delle variabili d'ambiente (per i test). */
        Builder envReader(Function<String, String> envReader) {
            this.envReader = envReader;
            return this;
        }

        /**
         * Crea il client.
         *
         * @throws ConfigurationException API key mancante o ambiente sconosciuto
         */
        public DokicasaClient build() {
            return new DokicasaClient(this);
        }

        private Builder copy() {
            Builder b = new Builder();
            b.apiKey = apiKey;
            b.tokenSupplier = tokenSupplier;
            b.environment = environment;
            b.environmentName = environmentName;
            b.baseUrl = baseUrl;
            b.timeout = timeout;
            b.retry = retry;
            b.polling = polling;
            b.headers.putAll(headers);
            b.actingUser = actingUser;
            b.actingUserHeader = actingUserHeader;
            b.transport = transport;
            b.logger = logger;
            b.onRequest = onRequest;
            b.onResponse = onResponse;
            b.trustedHosts.addAll(trustedHosts);
            b.sleeper = sleeper;
            b.clock = clock;
            b.envReader = envReader;
            return b;
        }

        private ClientConfig resolve() {
            Environment env = environment != null ? environment : Environment.resolve(environmentName);
            String url = baseUrl != null && !baseUrl.isEmpty() ? baseUrl : env.baseUrl();
            while (url.endsWith("/")) {
                url = url.substring(0, url.length() - 1);
            }

            Supplier<String> token = tokenSupplier;
            if (token == null) {
                String key = apiKey;
                if (key == null || key.isEmpty()) {
                    key = envReader == null ? null : envReader.apply("DOKICASA_API_KEY");
                }
                if (key == null || key.isEmpty()) {
                    throw new ConfigurationException("Serve l'API key: passa apiKey (o tokenSupplier) oppure imposta DOKICASA_API_KEY");
                }
                String fixed = key;
                token = () -> fixed;
            }

            Map<String, String> allHeaders = new LinkedHashMap<>(headers);
            if (actingUser != null) {
                allHeaders.put(actingUserHeader, actingUser);
            }

            List<String> hosts = new ArrayList<>();
            for (String h : trustedHosts) {
                String lower = h.toLowerCase(Locale.ROOT);
                if (!hosts.contains(lower)) {
                    hosts.add(lower);
                }
            }
            try {
                String baseHost = URI.create(url).getHost();
                if (baseHost != null && !hosts.contains(baseHost.toLowerCase(Locale.ROOT))) {
                    hosts.add(baseHost.toLowerCase(Locale.ROOT));
                }
            } catch (IllegalArgumentException e) {
                throw new ConfigurationException("baseUrl non valido: " + url);
            }

            HttpTransport t = transport != null ? transport : new JdkHttpTransport(timeout);
            return new ClientConfig(url, timeout, retry, polling, allHeaders, t, logger, token, hosts,
                    sleeper, clock, onRequest, onResponse);
        }
    }
}
