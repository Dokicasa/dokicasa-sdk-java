package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import it.dokicasa.sdk.exception.NetworkException;
import it.dokicasa.sdk.exception.NotFoundException;
import it.dokicasa.sdk.exception.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Il trasporto vero (java.net.http) contro un server HTTP locale: nessuna chiamata in rete.
 */
class JdkTransportTest {
    private HttpServer server;
    private String base;
    private final List<Map<String, String>> seen = new CopyOnWriteArrayList<>();

    @TempDir
    Path dir;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.setExecutor(Executors.newCachedThreadPool());
        server.createContext("/", this::handle);
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange ex) throws IOException {
        Map<String, String> info = new ConcurrentHashMap<>();
        info.put("method", ex.getRequestMethod());
        info.put("path", ex.getRequestURI().getRawPath());
        info.put("query", ex.getRequestURI().getRawQuery() == null ? "" : ex.getRequestURI().getRawQuery());
        info.put("body", new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        ex.getRequestHeaders().forEach((k, v) -> info.put("h:" + k.toLowerCase(), String.join(",", v)));
        seen.add(info);

        String path = ex.getRequestURI().getPath();
        switch (path) {
            case "/slow":
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                send(ex, 200, "application/json", "{}");
                break;
            case "/missing":
                send(ex, 404, "application/json", "{\"message\":\"No query results\"}");
                break;
            case "/redirect-same":
                ex.getResponseHeaders().add("Location", "/pdf");
                send(ex, 302, null, "");
                break;
            case "/redirect-other":
                // stesso server, host diverso (localhost invece di 127.0.0.1)
                ex.getResponseHeaders().add("Location", "http://localhost:" + server.getAddress().getPort() + "/pdf");
                send(ex, 302, null, "");
                break;
            case "/pdf":
                ex.getResponseHeaders().add("Content-Disposition", "attachment; filename=\"../visura.pdf\"");
                byte[] pdf = ("%PDF-1.4 " + "y".repeat(300_000)).getBytes(StandardCharsets.US_ASCII);
                ex.getResponseHeaders().add("Content-Type", "application/pdf");
                ex.sendResponseHeaders(200, pdf.length);
                try (OutputStream out = ex.getResponseBody()) {
                    out.write(pdf);
                }
                break;
            default:
                send(ex, 200, "application/json", "{\"ok\":true,\"path\":\"" + path + "\"}");
        }
    }

    private static void send(HttpExchange ex, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        if (type != null) {
            ex.getResponseHeaders().add("Content-Type", type);
        }
        ex.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            try (OutputStream out = ex.getResponseBody()) {
                out.write(bytes);
            }
        } else {
            ex.close();
        }
    }

    private DokicasaClient client(Duration timeout) {
        return DokicasaClient.builder().apiKey("segreta").baseUrl(base).timeout(timeout).disableRetry().build();
    }

    @Test
    void realRoundTripWithHeadersQueryAndJsonBody() {
        DokicasaClient dk = client(Duration.ofSeconds(5));
        JsonNode res = dk.scanner().update(7, Params.of("search_mode", "PROPERTY_OWNERS"));
        assertTrue(res.get("ok").asBoolean());
        Map<String, String> req = seen.get(0);
        assertEquals("PATCH", req.get("method"));
        assertEquals("/api/scanner-request/7", req.get("path"));
        assertEquals("{\"search_mode\":\"PROPERTY_OWNERS\"}", req.get("body"));
        assertEquals("Bearer segreta", req.get("h:authorization"));
        assertEquals("application/json", req.get("h:content-type"));
        assertEquals("dokicasa-java/" + DokicasaClient.VERSION, req.get("h:user-agent"));

        dk.scanner().results(7, Params.of("filters", Params.of("foglio", List.of("12"))));
        assertEquals("filters%5Bfoglio%5D%5B%5D=12", seen.get(1).get("query"));
        assertEquals("", seen.get(1).get("body"));
    }

    @Test
    void errorsAreTypedOverTheRealTransport() {
        assertThrows(NotFoundException.class, () -> client(Duration.ofSeconds(5)).http().get("/missing"));
    }

    @Test
    void timeoutOfTheSingleCall() {
        TimeoutException e = assertThrows(TimeoutException.class, () -> client(Duration.ofMillis(300)).http().get("/slow"));
        assertTrue(e.getMessage().contains("300 ms"));
    }

    @Test
    void connectionRefusedIsANetworkError() throws IOException {
        int port;
        try (java.net.ServerSocket s = new java.net.ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            port = s.getLocalPort();
        }
        DokicasaClient dk = DokicasaClient.builder().apiKey("segreta").baseUrl("http://127.0.0.1:" + port).disableRetry().build();
        NetworkException e = assertThrows(NetworkException.class, () -> dk.account().wallet());
        assertTrue(!e.getMessage().contains("segreta"));
    }

    @Test
    void redirectOnTheSameHostKeepsTheKeyAndStreamsTheFile() throws IOException {
        DownloadedFile file = client(Duration.ofSeconds(5)).scanner().downloadDocument("/redirect-same", dir);
        assertEquals(dir.resolve("visura.pdf"), file.path());
        assertEquals(300_009L, file.bytes());
        assertEquals(300_009L, Files.size(file.path()));
        assertEquals("Bearer segreta", seen.get(1).get("h:authorization"));
        assertEquals("*/*", seen.get(1).get("h:accept"));
    }

    @Test
    void redirectToAnotherHostDropsTheApiKey() {
        client(Duration.ofSeconds(5)).scanner().downloadDocument("/redirect-other", dir);
        assertEquals("Bearer segreta", seen.get(0).get("h:authorization"));
        assertNull(seen.get(1).get("h:authorization"));
    }

    @Test
    void theClientIsThreadSafe() throws Exception {
        DokicasaClient dk = client(Duration.ofSeconds(5));
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<JsonNode>> futures = new java.util.ArrayList<>();
            for (int i = 0; i < 40; i++) {
                int n = i;
                futures.add(pool.submit(() -> dk.as("email:u" + n + "@x.it").scanner().get(n)));
            }
            for (int i = 0; i < 40; i++) {
                assertEquals("/api/scanner-request/" + i, futures.get(i).get().get("path").asText());
            }
        } finally {
            pool.shutdownNow();
        }
        assertEquals(40, seen.size());
        assertTrue(seen.stream().allMatch(r -> r.get("h:x-dokicasa-user").equals("email:u" + r.get("path").replace("/api/scanner-request/", "") + "@x.it")));
    }
}
