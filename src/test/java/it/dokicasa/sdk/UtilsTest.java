package it.dokicasa.sdk;

import it.dokicasa.sdk.internal.Utils;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilsTest {

    private static String decode(String query) {
        return java.net.URLDecoder.decode(query, java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test
    void buildQuery() {
        assertEquals("", Utils.buildQuery(null));
        assertEquals("", Utils.buildQuery(Params.of("a", null)));
        assertEquals("?on=1&off=0&f[x][]=1&f[x][]=2&f[y]=z",
                decode(Utils.buildQuery(Params.of("on", true, "off", false, "f", Params.of("x", List.of(1, 2), "y", "z")))));
        assertEquals("?s=SUCCESS", Utils.buildQuery(Params.of("s", ScannerRequestStatus.SUCCESS)));
        assertEquals("?e=sandbox", Utils.buildQuery(Params.of("e", Environment.SANDBOX)));
        assertEquals("?t=visura-catasto", Utils.buildQuery(Params.of("t", ScanType.VISURA_CATASTO)));
        assertEquals("?q=a%20b%26c%2Fd", Utils.buildQuery(Map.of("q", "a b&c/d")));
    }

    @Test
    void rawUrlEncodeMatchesPhp() {
        assertEquals("citt%C3%A0%20-_.~", Utils.rawUrlEncode("città -_.~"));
        assertEquals("%5B%5D", Utils.rawUrlEncode("[]"));
    }

    @Test
    void parseRetryAfter() {
        assertEquals(7, Utils.parseRetryAfter("7"));
        assertEquals(2, Utils.parseRetryAfter("1.5"));
        assertEquals(0, Utils.parseRetryAfter("-3"));
        assertNull(Utils.parseRetryAfter(null));
        assertNull(Utils.parseRetryAfter(" "));
        assertNull(Utils.parseRetryAfter("boh"));
        long now = Instant.parse("2026-11-19T10:00:00Z").toEpochMilli();
        assertEquals(30, Utils.parseRetryAfter("Thu, 19 Nov 2026 10:00:30 GMT", now));
        assertEquals(0, Utils.parseRetryAfter("Thu, 19 Nov 2026 09:00:00 GMT", now));
        assertEquals(30, Utils.parseRetryAfter("Thursday, 19-Nov-26 10:00:30 GMT", now));
    }

    @Test
    void backoffDelayGrowsAndStaysBelowTheMax() {
        assertEquals(50, Utils.backoffDelay(0, 100, 1000, () -> 0.0));
        assertEquals(800, Utils.backoffDelay(3, 100, 1000, () -> 1.0));
        assertEquals(1000, Utils.backoffDelay(10, 100, 1000, () -> 1.0));
        assertEquals(1000, Utils.backoffDelay(500, 100, 1000, () -> 1.0));
        long random = Utils.backoffDelay(2, 100, 1000);
        assertTrue(random >= 200 && random <= 400);
    }

    @Test
    void filenameFromContentDisposition() {
        assertEquals("visura.pdf", Utils.filenameFromContentDisposition("attachment; filename=\"visura.pdf\""));
        assertEquals("mappa.pdf", Utils.filenameFromContentDisposition("inline; filename=mappa.pdf"));
        assertEquals("fallback.pdf", Utils.filenameFromContentDisposition("attachment; filename*=UTF-8''%E0%A4%A.pdf; filename=\"fallback.pdf\""));
        assertEquals("fallback.pdf", Utils.filenameFromContentDisposition("attachment; filename*=UTF-8''%FF%FE.pdf; filename=\"fallback.pdf\""));
        assertEquals("città.pdf", Utils.filenameFromContentDisposition("attachment; filename*=UTF-8''citt%C3%A0.pdf"));
        assertEquals("passwd", Utils.filenameFromContentDisposition("attachment; filename=\"../../etc/passwd\""));
        assertEquals("evil.pdf", Utils.filenameFromContentDisposition("attachment; filename*=UTF-8''..%2F..%2Fevil.pdf"));
        assertEquals("x.pdf", Utils.filenameFromContentDisposition("attachment; filename=\"C:\\\\tmp\\\\x.pdf\""));
        assertNull(Utils.filenameFromContentDisposition("attachment; filename=\"..\""));
        assertNull(Utils.filenameFromContentDisposition(null));
        assertNull(Utils.filenameFromContentDisposition("attachment"));
    }

    @Test
    void actingUserFormats() {
        assertEquals("wikicasa:1", ActingUser.format("wikicasa:1"));
        assertEquals("wikicasa:98765", ActingUser.format(Map.of("source", "wikicasa", "id", 98765)));
        assertEquals("email:mario@agenzia.it", ActingUser.format(Map.of("email", "mario@agenzia.it")));
        assertEquals("wikicasa:98765", ActingUser.of("wikicasa", 98765));
        assertEquals("email:mario@agenzia.it", ActingUser.email("mario@agenzia.it"));
        assertThrows(IllegalArgumentException.class, () -> ActingUser.format(Map.of("nome", "x")));
        assertThrows(IllegalArgumentException.class, () -> ActingUser.format(""));
    }

    @Test
    void finalStatusesAndEnvironments() {
        assertTrue(ScannerRequestStatus.isFinalStatus("SUCCESS"));
        assertTrue(ScannerRequestStatus.CANCELLED.isFinal());
        assertFalse(ScannerRequestStatus.isFinalStatus("SCANNING"));
        assertFalse(ScannerRequestStatus.isFinalStatus(null));
        assertEquals(ScannerRequestStatus.ERROR, ScannerRequestStatus.tryFrom("ERROR"));
        assertEquals("https://api.dokicasa.it", Environment.resolve(null).baseUrl());
        assertEquals("https://api-dev.dokicasa.it", Environment.resolve("sandbox").baseUrl());
        assertEquals(ScanType.MAPPA_SEZIONI, ScanType.fromValue("mappa-sezioni"));
        assertNull(ScanType.fromValue("boh"));
    }

    @Test
    void paramsHelpers() {
        Params p = Params.of("a", 1).with("b", null);
        assertTrue(p.containsKey("b"));
        assertEquals(List.of("a", "b", "c"), List.copyOf(p.merge(Map.of("c", 3)).keySet()));
        assertEquals(2, p.size());
        assertThrows(IllegalArgumentException.class, () -> Params.of("a"));
        assertThrows(IllegalArgumentException.class, () -> Params.of(1, 2));
    }

    @Test
    void enumsSerializeWithTheirApiValue() {
        assertEquals("{\"type\":\"visura-catasto\"}", it.dokicasa.sdk.internal.Json.encode(Params.of("type", ScanType.VISURA_CATASTO)));
    }
}
