package it.dokicasa.sdk.http;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Trasporto di default su {@code java.net.http.HttpClient} (Java 11+), thread-safe.
 *
 * <p>Segue fino a 5 redirect da solo: l'header Authorization non passa mai a un host diverso
 * (es. un link firmato su uno storage esterno), e un redirect da https a http viene rifiutato.
 */
public final class JdkHttpTransport implements HttpTransport {
    private static final int MAX_REDIRECTS = 5;

    private final HttpClient client;

    /** Client nuovo con il timeout di connessione indicato (al massimo 10 secondi). */
    public JdkHttpTransport(Duration timeout) {
        Duration connect = timeout == null || timeout.compareTo(Duration.ofSeconds(10)) > 0 ? Duration.ofSeconds(10) : timeout;
        this.client = HttpClient.newBuilder()
                .connectTimeout(connect)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    /**
     * Usa un HttpClient gia' configurato (proxy, SSLContext, executor...). Per non mandare la API
     * key altrove conviene {@code followRedirects(NEVER)}: i redirect li gestisce questa classe.
     */
    public JdkHttpTransport(HttpClient client) {
        this.client = client;
    }

    /** Il client sottostante. */
    public HttpClient client() {
        return client;
    }

    @Override
    public TransportResponse send(TransportRequest request) throws IOException, InterruptedException {
        String method = request.method();
        URI uri = request.uri();
        Map<String, String> headers = new LinkedHashMap<>(request.headers());
        byte[] body = request.body();

        for (int redirects = 0; ; redirects++) {
            HttpRequest.Builder builder = HttpRequest.newBuilder(uri);
            if (request.timeout() != null && !request.timeout().isZero() && !request.timeout().isNegative()) {
                builder.timeout(request.timeout());
            }
            headers.forEach(builder::header);
            HttpRequest.BodyPublisher publisher = body != null
                    ? HttpRequest.BodyPublishers.ofByteArray(body)
                    : HttpRequest.BodyPublishers.noBody();
            builder.method(method, publisher);

            HttpResponse<InputStream> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofInputStream());
            int status = response.statusCode();
            String location = response.headers().firstValue("Location").orElse(null);
            boolean redirect = (status == 301 || status == 302 || status == 303 || status == 307 || status == 308) && location != null;
            if (!redirect || redirects >= MAX_REDIRECTS) {
                return new TransportResponse(status, response.headers().map(), response.body());
            }
            response.body().close();

            URI next = uri.resolve(location);
            if ("https".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(next.getScheme())) {
                throw new IOException("Redirect da https a " + next.getScheme() + " rifiutato");
            }
            if (!sameHost(uri, next)) {
                headers.keySet().removeIf(name -> name.equalsIgnoreCase("Authorization") || name.equalsIgnoreCase("Cookie"));
            }
            if (status == 303 || ((status == 301 || status == 302) && !"GET".equals(method) && !"HEAD".equals(method))) {
                method = "GET";
                body = null;
                headers.keySet().removeIf(name -> name.equalsIgnoreCase("Content-Type"));
            }
            uri = next;
        }
    }

    private static boolean sameHost(URI a, URI b) {
        String ha = a.getHost() == null ? "" : a.getHost().toLowerCase(Locale.ROOT);
        String hb = b.getHost() == null ? "" : b.getHost().toLowerCase(Locale.ROOT);
        return ha.equals(hb) && port(a) == port(b);
    }

    private static int port(URI uri) {
        if (uri.getPort() != -1) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
