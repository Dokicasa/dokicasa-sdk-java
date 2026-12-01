package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.exception.AbortException;
import it.dokicasa.sdk.exception.DokicasaException;
import it.dokicasa.sdk.exception.NetworkException;
import it.dokicasa.sdk.exception.NotFoundException;
import it.dokicasa.sdk.exception.ScanFailedException;
import it.dokicasa.sdk.exception.ServiceUnavailableException;
import it.dokicasa.sdk.exception.TimeoutException;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScannerTest extends TestBase {
    private static final Params VISURA = Params.of("foglio", "12", "particella", "345", "comune", "Roma", "provincia", "RM", "tipo_visura", "ANALITICA");

    /** Server finto: la ricerca passa per gli stati in steps, poi resta sull'ultimo. */
    private static FakeTransport scanServer(List<Params> steps, Params fin) {
        AtomicInteger i = new AtomicInteger();
        return fake(req -> {
            if (req.method.equals("POST") && req.path.startsWith("/api/scanner/")) {
                return json(201, map("status", "ENQUEUED", "scanner_request_id", 42, "type", "VISURA-CATASTO", "polling_url", "/api/scanner-request/42/status"));
            }
            if (req.path.equals("/api/scanner-request/42/status")) {
                Params step = steps.get(Math.min(i.getAndIncrement(), steps.size() - 1));
                return json(200, map("id", 42).merge(step));
            }
            if (req.path.equals("/api/scanner-request/42")) {
                Params last = steps.get(steps.size() - 1);
                return json(200, map("id", 42, "type", "VISURA-CATASTO", "result", map("pdf_path", "https://api.dokicasa.it/api/visura-catasto/42"))
                        .merge(last).merge(fin));
            }
            return json(404, map("message", "not found"));
        });
    }

    private static FakeTransport scanServer(List<Params> steps) {
        return scanServer(steps, map());
    }

    private static Params step(String status, int percentage) {
        return map("status", status, "percentage", percentage);
    }

    @Test
    void runFollowsProgressAndReturnsTheFullRequest() {
        FakeTransport http = scanServer(List.of(step("ENQUEUED", 0), step("SCANNING", 40), step("SCANNING", 40), step("SUCCESS", 100)));
        List<String> progress = new ArrayList<>();
        JsonNode res = client(http).scanner().run(ScanType.VISURA_CATASTO, VISURA,
                ScanOptions.builder().onProgress(p -> progress.add(p.status() + ":" + (int) p.percentage() + ":" + p.source())).build());

        assertEquals("SUCCESS", res.get("status").asText());
        assertEquals("https://api.dokicasa.it/api/visura-catasto/42", dig(res, "result", "pdf_path").asText());
        // avanzamenti uguali consecutivi non si ripetono
        assertEquals(List.of("ENQUEUED:0:polling", "SCANNING:40:polling", "SUCCESS:100:polling"), progress);
        var first = http.call(0);
        assertEquals("POST", first.method);
        assertEquals("/api/scanner/visura-catasto", first.path);
        assertEquals(node(VISURA), first.body);
    }

    @Test
    void pollingSlowsDownWithTheDefaults() {
        List<Params> steps = new ArrayList<>(Collections.nCopies(8, step("SCANNING", 10)));
        steps.add(step("SUCCESS", 100));
        FakeTransport http = scanServer(steps);
        client(http).scanner().waitFor(42);
        // 2000 ms, poi x1.5 fino a 15000
        assertEquals(List.of(2000L, 3000L, 4500L, 6750L, 10125L, 15000L, 15000L, 15000L), clock.sleeps);
    }

    @Test
    void customPolling() {
        FakeTransport http = scanServer(List.of(step("SCANNING", 1), step("SCANNING", 2), step("SCANNING", 3), step("SUCCESS", 100)));
        client(http, b -> b.polling(PollingConfig.builder().intervalMs(100).maxIntervalMs(250).backoffFactor(2).build())).scanner().waitFor(42);
        assertEquals(List.of(100L, 200L, 250L), clock.sleeps);
    }

    @Test
    void errorThrowsScanFailedWithTheRequest() {
        FakeTransport http = scanServer(List.of(step("ERROR", 100)), map("details", "TIMEOUT"));
        ScanFailedException e = assertThrows(ScanFailedException.class, () -> client(http).scanner().run("visura-catasto", VISURA));
        assertEquals("SCAN_FAILED", e.getErrorCode());
        assertEquals("TIMEOUT", e.getRequest().get("details").asText());
    }

    @Test
    void throwOnFailureFalseReturnsTheFailedRequest() {
        FakeTransport http = scanServer(List.of(step("CANCELLED", 100)));
        JsonNode res = client(http).scanner().run("visura-catasto", VISURA, ScanOptions.builder().throwOnFailure(false).build());
        assertEquals("CANCELLED", res.get("status").asText());
    }

    @Test
    void toleratesTransientErrorsWhileWaiting() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(req -> {
            if (req.path.endsWith("/status") && n.incrementAndGet() <= 2) {
                return json(503, map("message", "riavvio"));
            }
            return json(200, map("id", 9, "status", "SUCCESS", "percentage", 100));
        });
        assertEquals("SUCCESS", client(http, DokicasaClient.Builder::disableRetry).scanner().waitFor(9).get("status").asText());
    }

    @Test
    void toleratesNetworkErrorsWhileWaiting() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(req -> {
            if (n.incrementAndGet() == 1) {
                throw new IOException("reset");
            }
            return json(200, map("id", 9, "status", "SUCCESS", "percentage", 100));
        });
        assertEquals("SUCCESS", client(http, DokicasaClient.Builder::disableRetry).scanner().waitFor(9).get("status").asText());
    }

    @Test
    void givesUpAfterTooManyConsecutiveErrors() {
        FakeTransport http = fake(r -> json(503, map("message", "giu")));
        assertThrows(ServiceUnavailableException.class, () -> client(http, DokicasaClient.Builder::disableRetry)
                .scanner().waitFor(9, ScanOptions.builder().maxConsecutiveErrors(3).build()));
        assertEquals(3, http.calls.size());
    }

    @Test
    void givesUpOnNetworkErrorsToo() {
        FakeTransport http = fake(r -> {
            throw new IOException("giu");
        });
        assertThrows(NetworkException.class, () -> client(http, DokicasaClient.Builder::disableRetry)
                .scanner().waitFor(9, ScanOptions.builder().maxConsecutiveErrors(2).build()));
        assertEquals(2, http.calls.size());
    }

    @Test
    void definitive4xxStopsImmediately() {
        FakeTransport http = fake(r -> json(404, map("message", "No query results")));
        assertThrows(NotFoundException.class, () -> client(http).scanner().waitFor(9));
        assertEquals(1, http.calls.size());
    }

    @Test
    void waitTimeout() {
        FakeTransport http = fake(r -> json(200, map("id", 9, "status", "SCANNING", "percentage", 10)));
        TimeoutException e = assertThrows(TimeoutException.class, () -> client(http).scanner().waitFor(9, ScanOptions.builder().timeoutMs(30_000).build()));
        assertEquals("TIMEOUT", e.getErrorCode());
        assertTrue(e.getMessage().contains("#9"));
        assertTrue(e.getMessage().contains("30 secondi"));
        // si ferma esattamente alla scadenza, senza dormire oltre
        assertEquals(30_000L, clock.elapsed());
    }

    @Test
    void cancellationTokenStopsTheWait() {
        FakeTransport http = fake(r -> json(200, map("id", 9, "status", "SCANNING", "percentage", 10)));
        CancellationToken token = new CancellationToken();
        clock.onSleep = ms -> {
            if (clock.elapsed() >= 5000) {
                token.cancel("utente uscito");
            }
        };
        AbortException e = assertThrows(AbortException.class, () -> client(http).scanner().waitFor(9, ScanOptions.builder().cancellation(token).build()));
        assertEquals("utente uscito", e.getMessage());
        assertTrue(clock.elapsed() < 6000);
        // con il token le pause sono a fette da 200 ms
        assertTrue(clock.sleeps.stream().allMatch(ms -> ms <= 200));
    }

    @Test
    void cancellationTokenWithExternalCheck() {
        FakeTransport http = fake(r -> json(200, map("id", 9, "status", "SCANNING", "percentage", 10)));
        AtomicInteger calls = new AtomicInteger();
        CancellationToken token = new CancellationToken(() -> calls.incrementAndGet() > 3);
        assertThrows(AbortException.class, () -> client(http).scanner().waitFor(9, ScanOptions.builder().cancellation(token).build()));
    }

    @Test
    void cancellationFromAnotherThread() throws Exception {
        FakeTransport http = fake(r -> json(200, map("id", 9, "status", "SCANNING", "percentage", 10)));
        CancellationToken token = new CancellationToken();
        DokicasaClient dk = client(http, b -> b.sleeper(ms -> Thread.sleep(1)).clock(() -> System.nanoTime() / 1_000_000L)
                .polling(PollingConfig.builder().intervalMs(5).maxIntervalMs(5).build()));
        Thread canceller = new Thread(() -> {
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            token.cancel();
        });
        canceller.start();
        assertThrows(AbortException.class, () -> dk.scanner().waitFor(9, ScanOptions.builder().cancellation(token).timeoutMs(10_000).build()));
        canceller.join();
    }

    @Test
    void onProgressWhileReturningFalseCancels() {
        FakeTransport http = fake(r -> json(200, map("id", 9, "status", "SCANNING", "percentage", 10)));
        AbortException e = assertThrows(AbortException.class, () -> client(http).scanner().waitFor(9, ScanOptions.builder().onProgressWhile(p -> false).build()));
        assertTrue(e.getMessage().contains("onProgress"));
    }

    static Stream<Arguments> downHealths() {
        return Stream.of(
                Arguments.of(map("status", "down", "accepting_requests", true, "types", map("VISURA-CATASTO", map("status", "down", "reason", "Sister fermo"))), "Servizio non disponibile per visura-catasto: Sister fermo"),
                Arguments.of(map("status", "ok", "accepting_requests", true, "maintenance", map("scanner_blocked", true)), "Servizio non disponibile per visura-catasto: ok"),
                Arguments.of(map("status", "degraded", "accepting_requests", false), "Servizio non disponibile per visura-catasto: degraded"));
    }

    @ParameterizedTest
    @MethodSource("downHealths")
    void checkHealthServiceDownLaunchesNothing(Params health, String message) {
        FakeTransport http = fake(r -> r.path.equals("/api/scanner/health") ? json(200, health) : json(201, map("scanner_request_id", 1)));
        ServiceUnavailableException e = assertThrows(ServiceUnavailableException.class,
                () -> client(http).scanner().create("visura-catasto", VISURA, ScanOptions.builder().checkHealth(true).build()));
        assertEquals("SERVICE_DOWN", e.getErrorCode());
        assertEquals(message, e.getMessage());
        assertEquals(503, e.getStatus());
        assertEquals(0, http.byMethod("POST").size());
    }

    @Test
    void checkHealthOkLaunchesWithAlias() {
        FakeTransport http = fake(r -> r.path.equals("/api/scanner/health")
                ? json(200, map("status", "ok", "accepting_requests", true, "types", map("LIST-ADDRESSES", map("status", "ok"))))
                : json(201, map("scanner_request_id", 1)));
        assertEquals(1, client(http).census().create(null, ScanOptions.builder().checkHealth(true).build()).get("scanner_request_id").asInt());
        assertEquals(1, http.byMethod("POST").size());
    }

    @Test
    void iterateResultsWalksEveryPage() {
        FakeTransport http = fake(req -> {
            int page = Integer.parseInt(req.queryParam("page"));
            return json(200, map("data", List.of(map("n", page * 10 + 1), map("n", page * 10 + 2)), "current_page", page, "last_page", 3, "total", 6));
        });
        List<Integer> rows = new ArrayList<>();
        for (JsonNode row : client(http).scanner().iterateResults(1)) {
            rows.add(row.get("n").asInt());
        }
        assertEquals(List.of(11, 12, 21, 22, 31, 32), rows);
        assertEquals(3, http.calls.size());
    }

    @Test
    void iterateResultsIsLazyAndKeepsTheFilters() {
        FakeTransport http = fake(req -> json(200, map("data", List.of(map("n", 1)), "current_page", 2, "last_page", 9)));
        Iterable<JsonNode> rows = client(http).scanner().iterateResults(1, map("page", 2, "per_page", 50, "filters", map("categoria", List.of("A/2"))));
        assertEquals(0, http.calls.size());
        rows.iterator().next();
        assertEquals(1, http.calls.size());
        assertEquals("page=2&per_page=50&filters[categoria][]=A/2", http.call(0).query);
    }

    @Test
    void iterateResultsStopsOnAnEmptyPageOrWithoutLastPage() {
        FakeTransport http = fake(req -> json(200, map("data", List.of(), "last_page", 5)));
        assertTrue(!client(http).scanner().iterateResults(1).iterator().hasNext());
        assertEquals(1, http.calls.size());
        FakeTransport noLast = fake(req -> json(200, map("data", List.of(map("n", 1)))));
        int count = 0;
        for (JsonNode ignored : client(noLast).scanner().iterateResults(1)) {
            count++;
        }
        assertEquals(1, count);
        assertEquals(1, noLast.calls.size());
    }

    static Stream<Arguments> endpoints() {
        return Stream.of(
                Arguments.of("get", (Consumer<DokicasaClient>) dk -> dk.scanner().get(7), "GET", "/api/scanner-request/7"),
                Arguments.of("status", (Consumer<DokicasaClient>) dk -> dk.scanner().status(7), "GET", "/api/scanner-request/7/status"),
                Arguments.of("filters", (Consumer<DokicasaClient>) dk -> dk.scanner().filters(7), "GET", "/api/scanner-request/7/filters"),
                Arguments.of("children", (Consumer<DokicasaClient>) dk -> dk.scanner().children(7), "GET", "/api/scanner-request/7/children"),
                Arguments.of("documents", (Consumer<DokicasaClient>) dk -> dk.scanner().documents(7, map("type", "VISURA")), "GET", "/api/scanner-request/7/documents"),
                Arguments.of("update", (Consumer<DokicasaClient>) dk -> dk.scanner().update(7, map("search_mode", "PROPERTY_OWNERS")), "PATCH", "/api/scanner-request/7"),
                Arguments.of("delete", (Consumer<DokicasaClient>) dk -> dk.scanner().delete(7), "DELETE", "/api/scanner-request/7"),
                Arguments.of("retry", (Consumer<DokicasaClient>) dk -> dk.scanner().retry(7), "POST", "/api/scanner-request/7/retry"),
                Arguments.of("exportXls", (Consumer<DokicasaClient>) dk -> dk.scanner().exportXls(7, map("comune", List.of("Roma"))), "POST", "/api/scanner-request/7/export-xls"),
                Arguments.of("exportXlsParticelle", (Consumer<DokicasaClient>) dk -> dk.scanner().exportXlsParticelle(7), "POST", "/api/scanner-request/7/export-xls-particelle"),
                Arguments.of("monitor", (Consumer<DokicasaClient>) dk -> dk.scanner().monitor(7, map("models", List.of())), "POST", "/api/scanner-request/7/monitor"),
                Arguments.of("saveToDatabase", (Consumer<DokicasaClient>) dk -> dk.scanner().saveToDatabase(7, List.of(map("model_name", "IMMOBILE", "model_id", 1))), "POST", "/api/scanner-request/7/saving-database"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("endpoints")
    void everyScannerEndpoint(String name, Consumer<DokicasaClient> call, String method, String path) {
        FakeTransport http = fake(r -> json(200, map()));
        call.accept(client(http, DokicasaClient.Builder::disableRetry));
        assertEquals(method, http.last().method);
        assertEquals(path, http.last().path);
    }

    @Test
    void paidPostsAreNeverRetriedAndBodiesAreRight() {
        FakeTransport http = fake(r -> json(503, map()));
        DokicasaClient dk = client(http);
        List<Runnable> calls = List.of(
                () -> dk.scanner().retry(7),
                () -> dk.scanner().exportXls(7),
                () -> dk.scanner().monitor(7, map("models", List.of())),
                () -> dk.scanner().saveToDatabase(7, List.of()),
                () -> dk.monitorings().renew(1),
                () -> dk.monitorings().fromCatasto(map("foglio", "1", "particella", "2", "comune", "Roma", "provincia", "RM")),
                () -> dk.scanner().create("catasto", map()),
                () -> dk.monitorings().reactivateAll());
        for (int i = 0; i < calls.size(); i++) {
            assertThrows(ServiceUnavailableException.class, calls.get(i)::run);
            assertEquals(i + 1, http.calls.size());
        }
        assertEquals("{\"models\":[]}", http.call(2).rawBody);
        assertEquals("{\"models\":[]}", http.call(3).rawBody);
        assertEquals("{}", http.call(0).rawBody);
    }

    @Test
    void documentsPassesTheTypeFilter() {
        FakeTransport http = fake(r -> json(200, map()));
        client(http).scanner().documents(7, map("type", "VISURA"));
        assertEquals("type=VISURA", http.last().query);
    }

    @Test
    void createPassesQueryAndHeaders() {
        FakeTransport http = fake(r -> json(201, map("scanner_request_id", 1)));
        client(http).scanner().create(ScanType.CATASTO, map("comune", "Roma"),
                ScanOptions.builder().query(map("debug", true)).header("X-Trace", "t1").build());
        assertEquals("/api/scanner/catasto", http.last().path);
        assertEquals("debug=1", http.last().query);
        assertEquals("t1", http.last().header("X-Trace"));
    }

    @Test
    void runWithoutAnIdIsAClearError() {
        FakeTransport http = fake(r -> json(201, map("status", "ENQUEUED")));
        DokicasaException e = assertThrows(DokicasaException.class, () -> client(http).scanner().run("catasto", map()));
        assertTrue(e.getMessage().contains("scanner_request_id"));
        assertEquals("UNEXPECTED_RESPONSE", e.getErrorCode());
    }

    @Test
    void runAcceptsANumericStringId() {
        FakeTransport http = fake(r -> r.method.equals("POST")
                ? json(201, map("scanner_request_id", "42"))
                : json(200, map("id", 42, "status", "SUCCESS", "percentage", 100)));
        assertEquals("SUCCESS", client(http).scanner().run("catasto", map()).get("status").asText());
        assertEquals("/api/scanner-request/42/status", http.call(1).path);
    }

    @Test
    void progressEventsCarryTheId() {
        FakeTransport http = scanServer(List.of(step("SUCCESS", 100)));
        List<ProgressEvent> events = new ArrayList<>();
        client(http).scanner().waitFor(42, ScanOptions.builder().onProgress(events::add).build());
        assertEquals(1, events.size());
        assertEquals(42, events.get(0).id());
        assertEquals(100.0, events.get(0).percentage());
        assertEquals(null, events.get(0).ownersLookup());
    }

    @Test
    void optionsAreImmutableCopies() {
        ScanOptions base = ScanOptions.builder().timeoutMs(1000).build();
        ScanOptions changed = base.toBuilder().throwOnFailure(false).build();
        assertTrue(base.throwOnFailure());
        assertEquals(1000, changed.timeout().toMillis());
        Map<String, Object> q = new java.util.HashMap<>(map("a", 1));
        RequestOptions r = RequestOptions.builder().query(q).build();
        q.put("b", 2);
        assertEquals(1, r.query().size());
    }
}
