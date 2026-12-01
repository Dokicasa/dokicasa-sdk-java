package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.node.TextNode;
import it.dokicasa.sdk.exception.ApiException;
import it.dokicasa.sdk.exception.AuthenticationException;
import it.dokicasa.sdk.exception.CensusInProgressException;
import it.dokicasa.sdk.exception.DokicasaException;
import it.dokicasa.sdk.exception.InsufficientFundsException;
import it.dokicasa.sdk.exception.NotFoundException;
import it.dokicasa.sdk.exception.PartnerPricingRequiredException;
import it.dokicasa.sdk.exception.PermissionException;
import it.dokicasa.sdk.exception.RateLimitException;
import it.dokicasa.sdk.exception.ScanFailedException;
import it.dokicasa.sdk.exception.ServerException;
import it.dokicasa.sdk.exception.ServiceUnavailableException;
import it.dokicasa.sdk.exception.ValidationException;
import it.dokicasa.sdk.support.FakeTransport;
import it.dokicasa.sdk.support.TestBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorsTest extends TestBase {

    static Stream<Arguments> responses() {
        return Stream.of(
                Arguments.of("credito insufficiente", 400, map("error", "AMOUNT_NOT_ENOUGH", "missing_amount", 4.5), InsufficientFundsException.class, "AMOUNT_NOT_ENOUGH"),
                Arguments.of("censimento in corso", 400, map("error", "PENDING_CENSIMENTO"), CensusInProgressException.class, "PENDING_CENSIMENTO"),
                Arguments.of("listino partner mancante", 403, map("error", "PARTNER_PRICING_REQUIRED", "scanner_type", "VISURA-CATASTO"), PartnerPricingRequiredException.class, "PARTNER_PRICING_REQUIRED"),
                Arguments.of("Sister fermo", 400, map("error", "SISTER_FORCE_BLOCK"), ServiceUnavailableException.class, "SISTER_FORCE_BLOCK"),
                Arguments.of("Sister con problemi", 400, map("error", "SISTER_PROBLEM"), ServiceUnavailableException.class, "SISTER_PROBLEM"),
                Arguments.of("ricerca fallita", 400, map("error", "SEARCH_FAILED"), ServiceUnavailableException.class, "SEARCH_FAILED"),
                Arguments.of("503", 503, map("message", "giu"), ServiceUnavailableException.class, "HTTP_503"),
                Arguments.of("token non valido", 401, map("message", "Unauthenticated."), AuthenticationException.class, "HTTP_401"),
                Arguments.of("403 generico", 403, map("error", "ORIGIN_NOT_ALLOWED"), PermissionException.class, "ORIGIN_NOT_ALLOWED"),
                Arguments.of("404", 404, map("message", "No query results"), NotFoundException.class, "HTTP_404"),
                Arguments.of("422", 422, map("message", "dati"), ValidationException.class, "HTTP_422"),
                Arguments.of("codice fiscale non valido", 500, map("error", "Tax Data not valid"), ValidationException.class, "INVALID_TAX_CODE"),
                Arguments.of("429", 429, map(), RateLimitException.class, "HTTP_429"),
                Arguments.of("502 testuale", 502, "Bad Gateway", ServerException.class, "HTTP_502"),
                Arguments.of("418", 418, null, ApiException.class, "HTTP_418"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("responses")
    void mapsStatusAndCodeToTheRightException(String name, int status, Object body, Class<?> type, String code) {
        FakeTransport http = fake(r -> body instanceof String ? text(status, "text/html", (String) body) : json(status, body));
        ApiException e = assertThrows(ApiException.class,
                () -> client(http, DokicasaClient.Builder::disableRetry).scanner().create("tax-data", map("tax_code", "X")));
        assertSame(type, e.getClass());
        assertEquals(code, e.getErrorCode());
        assertEquals(status, e.getStatus());
        assertEquals("POST", e.getMethod());
        assertEquals("https://api.dokicasa.it/api/scanner/tax-data", e.getUrl());
        assertTrue(e instanceof DokicasaException);
    }

    @Test
    void insufficientFundsDetails() {
        ApiException e = ApiException.fromResponse(400, node(map("error", "AMOUNT_NOT_ENOUGH", "missing_amount", 4.5,
                "wallet_balance", 1, "total_amount", "5.5", "checkout_link", "https://pay")), "POST", "u", null);
        InsufficientFundsException f = (InsufficientFundsException) e;
        assertEquals(4.5, f.missingAmount());
        assertEquals(1.0, f.walletBalance());
        assertEquals(5.5, f.totalAmount());
        assertEquals("https://pay", f.checkoutLink());

        InsufficientFundsException empty = (InsufficientFundsException) ApiException.fromResponse(400, node(map("error", "AMOUNT_NOT_ENOUGH")), "POST", "u", null);
        assertNull(empty.missingAmount());
        assertNull(empty.checkoutLink());
    }

    @Test
    void validationFieldsAndDuplicates() {
        ValidationException e = (ValidationException) ApiException.fromResponse(422,
                node(map("data", map("duplicate", List.of("Richiesta gia in corso"), "foglio", "obbligatorio"))), "POST", "u", null);
        assertTrue(e.isDuplicate());
        assertEquals(List.of("obbligatorio"), e.fields().get("foglio"));

        ValidationException errors = (ValidationException) ApiException.fromResponse(422,
                node(map("errors", map("comune", List.of("obbligatorio", "troppo corto")))), "POST", "u", null);
        assertEquals(Map.of("comune", List.of("obbligatorio", "troppo corto")), errors.fields());
        assertFalse(errors.isDuplicate());

        ValidationException empty = (ValidationException) ApiException.fromResponse(422, node(map("message", "no")), "POST", "u", null);
        assertEquals(Map.of(), empty.fields());
        assertFalse(empty.isDuplicate());

        ValidationException tax = (ValidationException) ApiException.fromResponse(500, node(map("error", "Tax Data not valid")), "POST", "u", null);
        assertEquals(Map.of("tax_code", List.of("Codice fiscale o partita IVA non valido")), tax.fields());
        assertEquals("INVALID_TAX_CODE", tax.getErrorCode());
    }

    @Test
    void messages() {
        assertEquals("<html>errore</html>", ApiException.fromResponse(500, TextNode.valueOf("<html>errore</html>"), "GET", "u", null).getMessage());
        assertEquals("Unauthenticated.", ApiException.fromResponse(401, node(map("message", "Unauthenticated.", "error", "X")), "GET", "u", null).getMessage());
        assertEquals("ORIGIN_NOT_ALLOWED", ApiException.fromResponse(403, node(map("error", "ORIGIN_NOT_ALLOWED")), "GET", "u", null).getMessage());
        assertEquals("Richiesta GET https://x/api fallita con stato 418", ApiException.fromResponse(418, null, "GET", "https://x/api", null).getMessage());
        String long400 = "à".repeat(400);
        assertEquals(300, ApiException.fromResponse(500, TextNode.valueOf(long400), "GET", "u", null).getMessage().length());
        // un error non testuale non diventa il codice
        assertEquals("HTTP_400", ApiException.fromResponse(400, node(map("error", map("x", 1))), "GET", "u", null).getErrorCode());

        PartnerPricingRequiredException partner = (PartnerPricingRequiredException) ApiException.fromResponse(403,
                node(map("error", "PARTNER_PRICING_REQUIRED", "scanner_type", "VISURA-CATASTO")), "POST", "u", null);
        assertEquals("VISURA-CATASTO", partner.scannerType());
        assertTrue(partner instanceof PermissionException);
    }

    @Test
    void rateLimitCarriesRetryAfter() {
        RateLimitException e = (RateLimitException) ApiException.fromResponse(429, null, "GET", "u", 7);
        assertEquals(7, e.retryAfterSeconds());
        assertNull(((RateLimitException) ApiException.fromResponse(429, null, "GET", "u", null)).retryAfterSeconds());
    }

    @Test
    void scanFailedCodes() {
        ScanFailedException failed = new ScanFailedException(node(map("id", 1, "status", "ERROR", "details", "TIMEOUT")));
        assertEquals("SCAN_FAILED", failed.getErrorCode());
        assertEquals("Ricerca #1 terminata con stato ERROR (TIMEOUT)", failed.getMessage());
        assertEquals("TIMEOUT", failed.getRequest().get("details").asText());
        assertEquals("SCAN_CANCELLED", new ScanFailedException(node(map("id", 1, "status", "CANCELLED"))).getErrorCode());
        assertEquals("Ricerca #? terminata con stato ERROR", new ScanFailedException(node(map())).getMessage());

        RuntimeException cause = new RuntimeException("origine");
        assertSame(cause, new DokicasaException("x", "Y", cause).getCause());
        assertEquals("DOKICASA_ERROR", new DokicasaException("x").getErrorCode());
    }

    @Test
    void everyErrorIsUnchecked() {
        assertTrue(RuntimeException.class.isAssignableFrom(DokicasaException.class));
    }

    @Test
    void ilMessaggioDel422DiceIlMotivo() {
        ApiException fields = ApiException.fromResponse(422, node(map("data", map("foglio", java.util.List.of("Il foglio non e' valido"), "comune", java.util.List.of("Obbligatorio")))), "POST", "u", null);
        assertEquals("foglio: Il foglio non e' valido; comune: Obbligatorio", fields.getMessage());

        ApiException duplicate = ApiException.fromResponse(422, node(map("data", map("duplicate", java.util.List.of("Hai gia' effettuato una richiesta identica, attendi il completamento.")))), "POST", "u", null);
        assertEquals("Hai gia' effettuato una richiesta identica, attendi il completamento.", duplicate.getMessage());
    }
}
