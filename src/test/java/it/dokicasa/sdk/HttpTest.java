package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.exception.AbortException;
import it.dokicasa.sdk.exception.ConfigurationException;
import it.dokicasa.sdk.exception.NetworkException;
import it.dokicasa.sdk.exception.RateLimitException;
import it.dokicasa.sdk.exception.ServerException;
import it.dokicasa.sdk.exception.TimeoutException;
import it.dokicasa.sdk.http.TransportResponse;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HttpTest extends TestBase {

    @Test
    void sendsBearerAcceptUserAgentAndLaravelQuery() {
        FakeTransport http = fake(r -> json(200, map("data", List.of(), "current_page", 1, "last_page", 1, "total", 0)));
        client(http).scanner().results(7, map("page", 2,
                "filters", map("foglio", List.of("12", "13"), "categoria", "A/2"),
                "include_soppressi", true));

        var call = http.call(0);
        assertEquals("Bearer tok", call.header("Authorization"));
        assertEquals("application/json", call.header("Accept"));
        assertEquals("dokicasa-java/" + DokicasaClient.VERSION, call.header("User-Agent"));
        assertTrue(call.url.startsWith("https://api.dokicasa.it/api/scanner-request/7/results?"));
        assertTrue(call.query.contains("filters[foglio][]=12&filters[foglio][]=13"), call.query);
        assertTrue(call.query.contains("filters[categoria]=A/2"), call.query);
        assertTrue(call.query.contains("include_soppressi=1"), call.query);
    }

    @Test
    void callsTokenSupplierOnEveryRequest() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http, b -> b.apiKey(null).tokenSupplier(() -> "t" + n.incrementAndGet()));
        dk.account().wallet();
        dk.account().wallet();
        assertEquals(List.of("Bearer t1", "Bearer t2"), http.calls.stream().map(c -> c.header("Authorization")).collect(Collectors.toList()));
    }

    @Test
    void tokenSupplierReturningNothingSendsNoAuthorization() {
        FakeTransport http = fake(r -> json(200, map()));
        client(http, b -> b.apiKey(null).tokenSupplier(() -> null)).account().wallet();
        client(http, b -> b.apiKey(null).tokenSupplier(() -> "")).account().wallet();
        assertNull(http.call(0).header("Authorization"));
        assertNull(http.call(1).header("Authorization"));
    }

    @Test
    void sandboxAndCustomBaseUrl() {
        FakeTransport a = fake(r -> json(200, map()));
        client(a, b -> b.environment("sandbox")).account().wallet();
        assertEquals("https://api-dev.dokicasa.it/api/users/me/wallet", a.call(0).url);

        FakeTransport b2 = fake(r -> json(200, map()));
        client(b2, b -> b.baseUrl("http://localhost:8001/")).account().wallet();
        assertEquals("http://localhost:8001/api/users/me/wallet", b2.call(0).url);

        FakeTransport c = fake(r -> json(200, map()));
        client(c, b -> b.environment(Environment.SANDBOX)).account().wallet();
        assertEquals("https://api-dev.dokicasa.it/api/users/me/wallet", c.call(0).url);
    }

    @Test
    void apiKeyFromEnvironment() {
        FakeTransport http = fake(r -> json(200, map()));
        client(http, b -> b.apiKey(null).envReader(name -> "DOKICASA_API_KEY".equals(name) ? "from-env" : null)).account().wallet();
        assertEquals("Bearer from-env", http.call(0).header("Authorization"));
    }

    @Test
    void missingApiKeyIsAConfigurationError() {
        FakeTransport http = fake(r -> json(200, map()));
        ConfigurationException e = assertThrows(ConfigurationException.class,
                () -> client(http, b -> b.apiKey(null).envReader(name -> null)));
        assertTrue(e.getMessage().contains("API key"));
        assertEquals("CONFIGURATION_ERROR", e.getErrorCode());
    }

    @Test
    void unknownEnvironmentIsAConfigurationError() {
        FakeTransport http = fake(r -> json(200, map()));
        ConfigurationException e = assertThrows(ConfigurationException.class, () -> client(http, b -> b.environment("staging")));
        assertTrue(e.getMessage().contains("Ambiente sconosciuto"));
    }

    @Test
    void retriesReadsOn503ThenSucceeds() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(r -> n.incrementAndGet() < 3 ? json(503, map("message", "giu")) : json(200, map("wallet", 10, "real_wallet", 10)));
        assertEquals(node(map("wallet", 10, "real_wallet", 10)), client(http).account().wallet());
        assertEquals(3, http.calls.size());
    }

    @Test
    void neverRetriesAPaidSearch() {
        FakeTransport http = fake(r -> json(502, map("message", "bad gateway")));
        ServerException e = assertThrows(ServerException.class, () -> client(http).scanner().create("catasto",
                map("foglio", "1", "particella", "2", "comune", "Roma", "search_catasto_type", "F")));
        assertEquals(502, e.getStatus());
        assertEquals(1, http.calls.size());
    }

    @Test
    void retryTrueForcesAPost() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(r -> n.incrementAndGet() < 2 ? json(503, map()) : json(200, map("ok", true)));
        JsonNode res = client(http).http().post("/idempotente", map(), RequestOptions.builder().retry(true).build());
        assertEquals(node(map("ok", true)), res);
        assertEquals(2, http.calls.size());
    }

    @Test
    void retryMethodsAreConfigurable() {
        AtomicInteger m = new AtomicInteger();
        FakeTransport put = fake(r -> m.incrementAndGet() < 2 ? json(503, map()) : json(200, map("ok", 1)));
        client(put, b -> b.retry(RetryConfig.builder().methods("GET", "put").baseDelayMs(1).maxDelayMs(1).build()))
                .http().put("/x", map("a", 1));
        assertEquals(2, put.calls.size());
    }

    @Test
    void retryFalseAndDisabledRetryNeverRetry() {
        FakeTransport http = fake(r -> json(503, map()));
        assertThrows(RuntimeException.class, () -> client(http).http().get("/x", RequestOptions.builder().retry(false).build()));
        assertEquals(1, http.calls.size());
        assertThrows(RuntimeException.class, () -> client(http, DokicasaClient.Builder::disableRetry).account().wallet());
        assertEquals(2, http.calls.size());
    }

    @Test
    void honoursRetryAfterOn429ThenThrowsRateLimit() {
        FakeTransport http = fake(r -> json(429, map("error", "Too Many"), "Retry-After", "2"));
        RateLimitException e = assertThrows(RateLimitException.class,
                () -> client(http, b -> b.retry(RetryConfig.builder().baseDelayMs(1).maxDelayMs(1000).build())).account().wallet());
        assertEquals(2, e.retryAfterSeconds());
        assertEquals("Too Many", e.getErrorCode());
        assertEquals(4, http.calls.size());
        // tre pause da 2 secondi (Retry-After), non il backoff
        assertEquals(List.of(2000L, 2000L, 2000L), clock.sleeps);
    }

    @Test
    void longRetryAfterIsCapped() {
        FakeTransport http = fake(r -> json(429, map(), "Retry-After", "3600"));
        RateLimitException e = assertThrows(RateLimitException.class,
                () -> client(http, b -> b.retry(RetryConfig.builder().maxRetries(1).baseDelayMs(1).maxDelayMs(10).build())).account().wallet());
        assertEquals(3600, e.retryAfterSeconds());
        assertEquals(List.of(60L), clock.sleeps);
    }

    @Test
    void retryAfterIsReadFromTheBody() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport body = fake(r -> n.incrementAndGet() == 1 ? json(429, map("retry_after_seconds", 1)) : json(200, map("ok", 1)));
        assertEquals(node(map("ok", 1)), client(body).account().wallet());
        // 1 secondo dal corpo, ma limitato a maxDelayMs x 6 (5 x 6 nel client di prova)
        assertEquals(List.of(30L), clock.sleeps);
        AtomicInteger m = new AtomicInteger();
        FakeTransport uncapped = fake(r -> m.incrementAndGet() == 1 ? json(429, map("retry_after_seconds", "1.2")) : json(200, map("ok", 1)));
        client(uncapped, b -> b.retry(RetryConfig.builder().maxDelayMs(10_000).build())).account().wallet();
        assertEquals(List.of(30L, 2000L), clock.sleeps);
    }

    @Test
    void backoffBetweenRetriesStaysWithinTheLimits() {
        FakeTransport http = fake(r -> json(500, map()));
        assertThrows(ServerException.class, () -> client(http, b -> b.retry(RetryConfig.builder().baseDelayMs(100).maxDelayMs(300).build())).account().wallet());
        assertEquals(3, clock.sleeps.size());
        assertTrue(clock.sleeps.get(0) >= 50 && clock.sleeps.get(0) <= 100, clock.sleeps.toString());
        assertTrue(clock.sleeps.get(1) >= 100 && clock.sleeps.get(1) <= 200, clock.sleeps.toString());
        assertTrue(clock.sleeps.get(2) >= 150 && clock.sleeps.get(2) <= 300, clock.sleeps.toString());
    }

    @Test
    void timeoutOfTheSingleCall() {
        FakeTransport http = fake(r -> {
            throw new HttpTimeoutException("request timed out");
        });
        TimeoutException e = assertThrows(TimeoutException.class, () -> client(http, DokicasaClient.Builder::disableRetry).account().wallet());
        assertEquals("TIMEOUT", e.getErrorCode());
        assertTrue(e.getMessage().contains("entro 60000 ms"), e.getMessage());
    }

    @Test
    void timeoutsAreRetriedOnReads() {
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(r -> {
            if (n.incrementAndGet() == 1) {
                throw new HttpTimeoutException("timed out");
            }
            return json(200, map("ok", 1));
        });
        assertEquals(node(map("ok", 1)), client(http).account().wallet());
        assertEquals(2, http.calls.size());
    }

    @Test
    void networkErrorAfterRetries() {
        FakeTransport http = fake(r -> {
            throw new ConnectException("Could not resolve host");
        });
        NetworkException e = assertThrows(NetworkException.class, () -> client(http).account().wallet());
        assertEquals("NETWORK_ERROR", e.getErrorCode());
        assertFalse(e.getMessage().contains("tok"));
        assertTrue(e.getCause() instanceof ConnectException);
        assertEquals(4, http.calls.size());
    }

    @Test
    void cancellationBeforeTheCall() {
        FakeTransport http = fake(r -> json(200, map()));
        CancellationToken token = new CancellationToken();
        token.cancel();
        AbortException e = assertThrows(AbortException.class, () -> client(http).account().wallet(RequestOptions.cancellable(token)));
        assertEquals("ABORTED", e.getErrorCode());
        assertEquals(0, http.calls.size());
    }

    @Test
    void cancellationDuringRetryPauses() {
        FakeTransport flaky = fake(r -> json(503, map()));
        CancellationToken token = new CancellationToken();
        clock.onSleep = ms -> token.cancel();
        assertThrows(AbortException.class, () -> client(flaky).account().wallet(RequestOptions.cancellable(token)));
        assertEquals(1, flaky.calls.size());
    }

    @Test
    void interruptedThreadBecomesAbort() {
        FakeTransport http = fake(r -> json(503, map()));
        DokicasaClient dk = client(http, b -> b.sleeper(ms -> {
            throw new InterruptedException();
        }));
        assertThrows(AbortException.class, () -> dk.account().wallet());
        assertTrue(Thread.interrupted(), "il flag di interruzione va ripristinato");
    }

    @Test
    void hooksNeverSeeTheApiKeyAndCanAddHeaders() {
        List<RequestInfo> requests = new ArrayList<>();
        List<ResponseInfo> responses = new ArrayList<>();
        FakeTransport http = fake(r -> json(200, map()));
        client(http, b -> b
                .onRequest(info -> {
                    requests.add(info);
                    return Map.of("X-Correlation-Id", "abc");
                })
                .onResponse(responses::add)).account().wallet();

        assertEquals("GET", requests.get(0).method());
        assertEquals(0, requests.get(0).attempt());
        assertEquals("Bearer ***", requests.get(0).headers().get("Authorization"));
        assertEquals(200, responses.get(0).status());
        assertNull(responses.get(0).error());
        assertFalse(requests.toString().contains("tok"));
        assertFalse(responses.get(0).headers().toString().contains("Bearer tok"));
        assertEquals("abc", http.call(0).header("X-Correlation-Id"));
        assertEquals("Bearer tok", http.call(0).header("Authorization"));
    }

    @Test
    void onResponseSeesNetworkErrorsWithStatusZero() {
        List<ResponseInfo> responses = new ArrayList<>();
        FakeTransport http = fake(r -> {
            throw new IOException("Connection reset");
        });
        assertThrows(NetworkException.class, () -> client(http, b -> b.disableRetry().onResponse(responses::add)).account().wallet());
        assertEquals(0, responses.get(0).status());
        assertTrue(responses.get(0).error() instanceof NetworkException);
    }

    @Test
    void loggerReceivesRetriesWithoutTheApiKey() {
        List<String> logs = new ArrayList<>();
        AtomicInteger n = new AtomicInteger();
        FakeTransport http = fake(r -> n.incrementAndGet() < 2 ? json(503, map()) : json(200, map()));
        client(http, b -> b.logger((level, msg, ctx) -> logs.add(level + " " + msg + " " + ctx))).account().wallet();
        assertEquals(1, logs.size());
        assertTrue(logs.get(0).contains("[dokicasa] ritento la chiamata"));
        assertFalse(logs.get(0).contains("tok"));
    }

    @Test
    void specialBodies() {
        Deque<TransportResponse> replies = new ArrayDeque<>(Arrays.asList(
                TransportResponse.of(204, Map.of(), (String) null),
                text(200, "text/plain", "ok"),
                text(200, "application/json", "{rotto"),
                text(200, null, "{\"a\":1}"),
                text(200, null, "")));
        FakeTransport http = fake(r -> replies.removeFirst());
        DokicasaClient dk = client(http);
        assertNull(dk.http().get("/a"));
        assertEquals("ok", dk.http().get("/b").asText());
        assertEquals("{rotto", dk.http().get("/c").asText());
        assertEquals(node(map("a", 1)), dk.http().get("/d"));
        assertNull(dk.http().get("/e"));
    }

    @Test
    void rawStringBodiesGetNoJsonContentTypeAndEmptyMapsBecomeObjects() {
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http);
        dk.http().post("/raw", "a=b", RequestOptions.builder().header("Content-Type", "application/x-www-form-urlencoded").build());
        dk.http().post("/vuoto", Collections.emptyMap());
        dk.http().post("/byte", "x".getBytes());
        assertEquals("application/x-www-form-urlencoded", http.call(0).header("Content-Type"));
        assertEquals("a=b", http.call(0).rawBody);
        assertEquals("application/json", http.call(1).header("Content-Type"));
        assertEquals("{}", http.call(1).rawBody);
        assertNull(http.call(2).header("Content-Type"));
        assertEquals("x", http.call(2).rawBody);
    }

    @Test
    void getNeverSendsABodyAbsoluteUrlsStayAndForeignHostsGetNoApiKey() {
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http);
        dk.http().request("GET", "https://altro.esempio.it/x", map("a", 1), null);
        assertEquals("https://altro.esempio.it/x", http.call(0).url);
        assertEquals("", http.call(0).rawBody);
        assertNull(http.call(0).header("Authorization"));

        dk.http().get("https://api-dev.dokicasa.it/api/visura-catasto/1");
        assertEquals("Bearer tok", http.call(1).header("Authorization"));

        client(http, b -> b.trustedHost("files.partner.it")).http().get("https://files.partner.it/doc.pdf");
        assertEquals("Bearer tok", http.call(2).header("Authorization"));
    }

    @Test
    void dokicasaSubdomainsOnlyOverHttps() {
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http);
        dk.http().get("http://files.dokicasa.it/x");
        dk.http().get("https://files.dokicasa.it/x");
        dk.http().get("https://evil-dokicasa.it/x");
        dk.http().get("https://dokicasa.it.evil.com/x");
        assertNull(http.call(0).header("Authorization"));
        assertEquals("Bearer tok", http.call(1).header("Authorization"));
        assertNull(http.call(2).header("Authorization"));
        assertNull(http.call(3).header("Authorization"));
    }

    @Test
    void urlJoinsBaseQueryAndExistingQuery() {
        DokicasaClient dk = client(fake(r -> json(200, map())));
        assertEquals("https://api.dokicasa.it/api/x", dk.http().url("api/x"));
        assertEquals("https://api.dokicasa.it/api/x?a=1", dk.http().url("/api/x", map("a", 1)));
        assertEquals("https://h.it/p?z=0&a=1", dk.http().url("https://h.it/p?z=0", map("a", 1)));
    }

    @Test
    void extraHeadersAndOptionHeaders() {
        FakeTransport http = fake(r -> json(200, map()));
        client(http, b -> b.header("X-App", "crm")).account().wallet(RequestOptions.builder().header("X-Req", "1").build());
        assertEquals("crm", http.call(0).header("X-App"));
        assertEquals("1", http.call(0).header("X-Req"));
    }

    @Test
    void jsonWrapsScalarsAndEmptyBodies() {
        Deque<TransportResponse> replies = new ArrayDeque<>(Arrays.asList(
                json(200, null), json(200, List.of(1, 2, 3)), text(200, null, "ok")));
        FakeTransport http = fake(r -> replies.removeFirst());
        DokicasaClient dk = client(http);
        assertEquals(node(map()), dk.scanner().delete(1));
        assertEquals(node(List.of(1, 2, 3)), dk.monitorings().ids());
        assertEquals(node(map("value", "ok")), dk.account().wallet());
    }

    @Test
    void asSharesTheTransportAndAddsOnlyTheHeader() {
        FakeTransport http = fake(r -> json(200, map()));
        DokicasaClient dk = client(http);
        DokicasaClient agent = dk.as("wikicasa:1");
        assertSame(dk.config().transport(), agent.config().transport());
        assertEquals(Map.of("X-Dokicasa-User", "wikicasa:1"), agent.config().headers());
        assertEquals(Map.of(), dk.config().headers());
    }

    @Test
    void defaultTransportIsTheJdkClient() {
        DokicasaClient dk = DokicasaClient.builder().apiKey("x").build();
        assertTrue(dk.config().transport() instanceof it.dokicasa.sdk.http.JdkHttpTransport);
        assertSame(dk.config().transport(), dk.as("email:a@b.it").config().transport());
        assertEquals("https://api.dokicasa.it", dk.config().baseUrl());
        assertTrue(dk.config().trustedHosts().contains("api.dokicasa.it"));
    }
}
