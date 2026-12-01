package it.dokicasa.sdk.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import it.dokicasa.sdk.CancellationToken;
import it.dokicasa.sdk.ClientConfig;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.DownloadedFile;
import it.dokicasa.sdk.RequestInfo;
import it.dokicasa.sdk.RequestOptions;
import it.dokicasa.sdk.ResponseInfo;
import it.dokicasa.sdk.RetryConfig;
import it.dokicasa.sdk.exception.AbortException;
import it.dokicasa.sdk.exception.ApiException;
import it.dokicasa.sdk.exception.DokicasaException;
import it.dokicasa.sdk.exception.NetworkException;
import it.dokicasa.sdk.exception.RateLimitException;
import it.dokicasa.sdk.exception.TimeoutException;
import it.dokicasa.sdk.internal.Json;
import it.dokicasa.sdk.internal.StreamCopier;
import it.dokicasa.sdk.internal.Utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Client HTTP dell'SDK: autenticazione, ritentativi, Retry-After, annullamento ed errori
 * tipizzati. Si ottiene con {@link DokicasaClient#http()} per chiamare endpoint non ancora
 * coperti dalle risorse. Thread-safe.
 *
 * <p>Corpo delle richieste: {@code null} = nessun corpo; {@code String} o {@code byte[]} = inviati
 * cosi' come sono; qualsiasi altro valore (Map, {@code Params}, JsonNode, POJO) = JSON con
 * {@code Content-Type: application/json}.
 */
public final class DokicasaHttp {
    private static final Pattern ABSOLUTE = Pattern.compile("^https?://.*", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern JSON_START = Pattern.compile("^\\s*[{\\[].*", Pattern.DOTALL);

    private final ClientConfig config;

    public DokicasaHttp(ClientConfig config) {
        this.config = config;
    }

    public String baseUrl() {
        return config.baseUrl();
    }

    /**
     * Chiamata generica. Restituisce il JSON decodificato, un nodo di testo per le risposte non
     * JSON, oppure null per 204 e corpi vuoti.
     */
    public JsonNode request(String method, String path, Object body, RequestOptions options) {
        RequestOptions opts = options == null ? RequestOptions.none() : options;
        try (TransportResponse response = send(method.toUpperCase(Locale.ROOT), path, body, opts)) {
            return parseBody(response.status(), response.header("Content-Type"), readAll(response));
        } catch (IOException e) {
            throw new NetworkException(String.format("Lettura della risposta %s %s non riuscita: %s", method, path, e.getMessage()), e);
        }
    }

    public JsonNode get(String path) {
        return request("GET", path, null, null);
    }

    public JsonNode get(String path, RequestOptions options) {
        return request("GET", path, null, options);
    }

    public JsonNode post(String path, Object body) {
        return request("POST", path, body, null);
    }

    public JsonNode post(String path, Object body, RequestOptions options) {
        return request("POST", path, body, options);
    }

    public JsonNode patch(String path, Object body) {
        return request("PATCH", path, body, null);
    }

    public JsonNode patch(String path, Object body, RequestOptions options) {
        return request("PATCH", path, body, options);
    }

    public JsonNode put(String path, Object body) {
        return request("PUT", path, body, null);
    }

    public JsonNode put(String path, Object body, RequestOptions options) {
        return request("PUT", path, body, options);
    }

    public JsonNode delete(String path) {
        return request("DELETE", path, null, null);
    }

    public JsonNode delete(String path, RequestOptions options) {
        return request("DELETE", path, null, options);
    }

    /**
     * Come {@link #request} ma sempre con un contenitore JSON: corpo vuoto = oggetto vuoto,
     * scalare = {@code {"value": ...}}.
     */
    public JsonNode json(String method, String path, Object body, RequestOptions options) {
        JsonNode data = request(method, path, body, options);
        if (data == null || data.isNull() || data.isMissingNode()) {
            return Json.nodes().objectNode();
        }
        if (data.isContainerNode()) {
            return data;
        }
        ObjectNode wrapped = Json.nodes().objectNode();
        wrapped.set("value", data);
        return wrapped;
    }

    /**
     * Scarica un file a blocchi su un percorso: un file, oppure una cartella esistente (il nome
     * arriva dal server, ripulito da eventuali percorsi).
     */
    public DownloadedFile download(String pathOrUrl, Path to, RequestOptions options) {
        RequestOptions opts = withAcceptAll(options);
        try (TransportResponse response = send("GET", pathOrUrl, null, opts)) {
            String filename = Utils.filenameFromContentDisposition(response.header("Content-Disposition"));
            Path target = StreamCopier.target(to, filename);
            long bytes = StreamCopier.copy(response.body(), target, opts.cancellation());
            return new DownloadedFile(response.header("Content-Type"), filename, null, target, bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Scarica un file a blocchi su un OutputStream (che resta aperto). */
    public DownloadedFile download(String pathOrUrl, OutputStream to, RequestOptions options) {
        if (to == null) {
            throw new IllegalArgumentException("Destinazione non valida: serve un percorso o un OutputStream");
        }
        RequestOptions opts = withAcceptAll(options);
        try (TransportResponse response = send("GET", pathOrUrl, null, opts)) {
            String filename = Utils.filenameFromContentDisposition(response.header("Content-Disposition"));
            long bytes = StreamCopier.copy(response.body(), to, opts.cancellation());
            return new DownloadedFile(response.header("Content-Type"), filename, null, null, bytes);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Scarica un file lasciando aperto lo stream della risposta ({@link DownloadedFile#body()}):
     * va letto o salvato e poi chiuso (try-with-resources).
     */
    public DownloadedFile download(String pathOrUrl, RequestOptions options) {
        TransportResponse response = send("GET", pathOrUrl, null, withAcceptAll(options));
        String filename = Utils.filenameFromContentDisposition(response.header("Content-Disposition"));
        return new DownloadedFile(response.header("Content-Type"), filename, response.body(), null, response.contentLength());
    }

    /** URL assoluto: i path relativi si appoggiano al baseUrl, gli URL completi restano tali. */
    public String url(String pathOrUrl, Map<String, ?> query) {
        String base = ABSOLUTE.matcher(pathOrUrl).matches()
                ? pathOrUrl
                : config.baseUrl() + "/" + stripLeadingSlashes(pathOrUrl);
        String qs = Utils.buildQuery(query);
        if (!qs.isEmpty() && base.contains("?")) {
            qs = "&" + qs.substring(1);
        }
        return base + qs;
    }

    /** URL assoluto senza query. */
    public String url(String pathOrUrl) {
        return url(pathOrUrl, null);
    }

    /** Pausa annullabile: dorme a fette di 200 ms e controlla il token. */
    public void sleep(long ms, CancellationToken cancellation) {
        if (cancellation != null) {
            cancellation.throwIfCancelled();
        }
        try {
            if (cancellation == null) {
                config.sleeper().sleep(ms);
                return;
            }
            long end = now() + ms;
            long left;
            while ((left = end - now()) > 0) {
                config.sleeper().sleep(Math.min(left, 200));
                cancellation.throwIfCancelled();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AbortException("Attesa interrotta", e);
        }
    }

    /** Orologio del client in millisecondi. */
    public long now() {
        return config.clock().getAsLong();
    }

    private static RequestOptions withAcceptAll(RequestOptions options) {
        RequestOptions opts = options == null ? RequestOptions.none() : options;
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Accept", "*/*");
        for (Map.Entry<String, String> e : opts.headers().entrySet()) {
            putHeader(headers, e.getKey(), e.getValue());
        }
        return opts.toBuilder().headers(headers).build();
    }

    private TransportResponse send(String method, String path, Object body, RequestOptions options) {
        String url = url(path, options.query());
        RetryConfig retry = config.retry();
        Boolean forced = options.retry();
        boolean retryAllowed = Boolean.FALSE.equals(forced) ? false
                : (Boolean.TRUE.equals(forced) || (retry.enabled() && retry.methods().contains(method)));
        int maxRetries = retry.enabled() && retryAllowed ? retry.maxRetries() : 0;
        CancellationToken cancellation = options.cancellation();

        for (int attempt = 0; ; attempt++) {
            try {
                return attempt(method, url, body, options, attempt);
            } catch (DokicasaException error) {
                Long delay = retryDelay(error, attempt, maxRetries);
                if (delay == null) {
                    throw error;
                }
                Map<String, Object> context = new LinkedHashMap<>();
                context.put("method", method);
                context.put("url", url);
                context.put("attempt", attempt + 1);
                context.put("delayMs", delay);
                context.put("error", error.getMessage());
                config.logger().log(java.util.logging.Level.WARNING, "[dokicasa] ritento la chiamata", context);
                sleep(delay, cancellation);
            }
        }
    }

    private TransportResponse attempt(String method, String url, Object body, RequestOptions options, int attempt) {
        CancellationToken cancellation = options.cancellation();
        if (cancellation != null) {
            cancellation.throwIfCancelled();
        }
        String token = config.tokenSupplier() == null ? null : config.tokenSupplier().get();
        if (token != null && token.isEmpty()) {
            token = null;
        }

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Accept", "application/json");
        headers.put("User-Agent", "dokicasa-java/" + DokicasaClient.VERSION);
        config.headers().forEach((k, v) -> putHeader(headers, k, v));
        options.headers().forEach((k, v) -> putHeader(headers, k, v));
        if (token != null && mayReceiveToken(url)) {
            putHeader(headers, "Authorization", "Bearer " + token);
        }

        byte[] payload = null;
        if (body != null && !"GET".equals(method) && !"HEAD".equals(method)) {
            if (body instanceof byte[]) {
                payload = (byte[]) body;
            } else if (body instanceof String) {
                payload = ((String) body).getBytes(StandardCharsets.UTF_8);
            } else {
                if (headerValue(headers, "Content-Type") == null) {
                    headers.put("Content-Type", "application/json");
                }
                payload = Json.encode(body).getBytes(StandardCharsets.UTF_8);
            }
        }

        // gli hook non vedono mai la API key; onRequest puo' restituire header da aggiungere
        RequestInfo info = new RequestInfo(method, url, attempt, Collections.unmodifiableMap(redact(headers)));
        if (config.onRequest() != null) {
            Map<String, String> extra = config.onRequest().apply(info);
            if (extra != null) {
                extra.forEach((k, v) -> {
                    if (k != null && v != null) {
                        putHeader(headers, k, v);
                    }
                });
            }
        }

        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new DokicasaException("URL non valido: " + url, "INVALID_URL", e);
        }
        TransportRequest request = new TransportRequest(method, uri, headers, payload, config.timeout());

        long started = now();
        TransportResponse response;
        try {
            response = config.transport().send(request);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AbortException("Chiamata interrotta", e);
        } catch (IOException e) {
            DokicasaException wrapped = isTimeout(e)
                    ? new TimeoutException(String.format("Nessuna risposta da %s %s entro %d ms", method, url, config.timeout().toMillis()), e)
                    : new NetworkException(String.format("Chiamata %s %s non riuscita: %s", method, url, describe(e)), e);
            notifyResponse(new ResponseInfo(info, 0, now() - started, wrapped));
            throw wrapped;
        }

        int status = response.status();
        notifyResponse(new ResponseInfo(info, status, now() - started, null));
        if (status >= 200 && status < 300) {
            return response;
        }

        JsonNode parsed = null;
        try (TransportResponse r = response) {
            parsed = parseBody(status, r.header("Content-Type"), readAll(r));
        } catch (IOException | RuntimeException ignored) {
            // corpo illeggibile: si va avanti senza
        }
        Integer retryAfter = Utils.parseRetryAfter(response.header("Retry-After"));
        if (retryAfter == null && parsed != null && parsed.isObject()) {
            JsonNode ra = parsed.get("retry_after_seconds");
            if (ra != null && (ra.isNumber() || (ra.isTextual() && Utils.isNumeric(ra.asText().trim())))) {
                retryAfter = (int) Math.ceil(Math.max(0, ra.isNumber() ? ra.asDouble() : Double.parseDouble(ra.asText().trim())));
            }
        }
        throw ApiException.fromResponse(status, parsed, method, url, retryAfter);
    }

    /** Attesa prima del prossimo tentativo, o null se non si ritenta. */
    private Long retryDelay(DokicasaException error, int attempt, int maxRetries) {
        RetryConfig retry = config.retry();
        if (!retry.enabled() || attempt >= maxRetries || error instanceof AbortException) {
            return null;
        }
        boolean temporary = error instanceof NetworkException
                || error instanceof TimeoutException
                || (error instanceof ApiException && retry.statuses().contains(((ApiException) error).getStatus()));
        if (!temporary) {
            return null;
        }
        if (error instanceof RateLimitException && ((RateLimitException) error).retryAfterSeconds() != null) {
            return Math.min(((RateLimitException) error).retryAfterSeconds() * 1000L, retry.maxDelayMs() * 6);
        }
        return Utils.backoffDelay(attempt, retry.baseDelayMs(), retry.maxDelayMs());
    }

    private static byte[] readAll(TransportResponse response) throws IOException {
        try (InputStream in = response.body()) {
            return in.readAllBytes();
        }
    }

    private static JsonNode parseBody(int status, String contentType, byte[] bytes) {
        if (status == 204 || bytes.length == 0) {
            return null;
        }
        String text = new String(bytes, StandardCharsets.UTF_8);
        if (text.isEmpty()) {
            return null;
        }
        boolean json = (contentType != null && contentType.toLowerCase(Locale.ROOT).contains("json")) || JSON_START.matcher(text).matches();
        if (json) {
            try {
                return Json.decode(text);
            } catch (IOException e) {
                return TextNode.valueOf(text);
            }
        }
        return TextNode.valueOf(text);
    }

    /**
     * La API key va solo agli host fidati: quello del baseUrl, quelli in trustedHosts e
     * *.dokicasa.it in https. Un URL assoluto altrove (es. un link esterno) non la riceve.
     */
    private boolean mayReceiveToken(String url) {
        String host;
        try {
            host = URI.create(url).getHost();
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (host == null) {
            return true;
        }
        host = host.toLowerCase(Locale.ROOT);
        if (config.trustedHosts().contains(host)) {
            return true;
        }
        return url.toLowerCase(Locale.ROOT).startsWith("https://") && (host.equals("dokicasa.it") || host.endsWith(".dokicasa.it"));
    }

    private void notifyResponse(ResponseInfo info) {
        if (config.onResponse() != null) {
            config.onResponse().accept(info);
        }
    }

    private static void putHeader(Map<String, String> headers, String name, String value) {
        headers.keySet().removeIf(k -> k.equalsIgnoreCase(name));
        headers.put(name, value);
    }

    private static String headerValue(Map<String, String> headers, String name) {
        for (Map.Entry<String, String> e : headers.entrySet()) {
            if (e.getKey().equalsIgnoreCase(name)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static Map<String, String> redact(Map<String, String> headers) {
        Map<String, String> copy = new LinkedHashMap<>(headers);
        copy.replaceAll((k, v) -> k.equalsIgnoreCase("Authorization") ? "Bearer ***" : v);
        return copy;
    }

    private static boolean isTimeout(IOException e) {
        if (e instanceof HttpTimeoutException || e instanceof SocketTimeoutException) {
            return true;
        }
        String message = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        return message.contains("timed out") || message.contains("timeout");
    }

    private static String describe(IOException e) {
        String message = e.getMessage();
        return message == null || message.isEmpty() ? e.getClass().getSimpleName() : message;
    }

    private static String stripLeadingSlashes(String path) {
        int i = 0;
        while (i < path.length() && path.charAt(i) == '/') {
            i++;
        }
        return path.substring(i);
    }
}
