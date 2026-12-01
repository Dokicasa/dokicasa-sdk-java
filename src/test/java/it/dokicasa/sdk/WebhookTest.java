package it.dokicasa.sdk;

import it.dokicasa.sdk.exception.WebhookSignatureException;
import it.dokicasa.sdk.internal.Json;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookTest {
    private static final String SECRET = "api-token-del-partner";
    private static final String BODY = "{\"scanner_request\":{\"id\":42,\"status\":\"SUCCESS\"}}";

    /** HMAC calcolato a parte, senza passare dall'SDK. */
    private static String signature(String body) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        StringBuilder sb = new StringBuilder();
        for (byte b : mac.doFinal(body.getBytes(StandardCharsets.UTF_8))) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Test
    void validSignature() throws Exception {
        assertTrue(Webhook.verify(BODY, signature(BODY), SECRET));
        assertTrue(Webhook.verify(BODY, " " + signature(BODY).toUpperCase(Locale.ROOT) + " ", SECRET));
        assertTrue(Webhook.verify(BODY.getBytes(StandardCharsets.UTF_8), signature(BODY), SECRET));
        assertEquals(signature(BODY), Webhook.sign(BODY, SECRET));
    }

    @Test
    void invalidMissingOrTamperedSignature() throws Exception {
        assertFalse(Webhook.verify(BODY, "abc", SECRET));
        assertFalse(Webhook.verify(BODY, null, SECRET));
        assertFalse(Webhook.verify(BODY, "", SECRET));
        assertFalse(Webhook.verify(BODY + " ", signature(BODY), SECRET));
        assertFalse(Webhook.verify(BODY, signature(BODY), ""));
        assertFalse(Webhook.verify(BODY, signature(BODY), null));
        assertFalse(Webhook.verify((String) null, signature(BODY), SECRET));
        assertFalse(Webhook.verify(BODY, signature(BODY), "altro-token"));
    }

    @Test
    void unicodeBodiesAreSignedOnTheirUtf8Bytes() throws Exception {
        String body = "{\"citta\":\"Città\"}";
        assertTrue(Webhook.verify(body.getBytes(StandardCharsets.UTF_8), signature(body), SECRET));
    }

    @Test
    void parseReturnsTheJsonOnlyWithAValidSignature() throws Exception {
        assertEquals(Json.decode(BODY), Webhook.parse(BODY, signature(BODY), SECRET));
        assertEquals(Json.decode(BODY), Webhook.parse(BODY.getBytes(StandardCharsets.UTF_8), signature(BODY), SECRET));

        WebhookSignatureException e = assertThrows(WebhookSignatureException.class, () -> Webhook.parse(BODY, "x", SECRET));
        assertEquals("Firma del webhook non valida", e.getMessage());
        assertEquals("INVALID_SIGNATURE", e.getErrorCode());
    }

    @Test
    void signedButNotJson() throws Exception {
        WebhookSignatureException e = assertThrows(WebhookSignatureException.class, () -> Webhook.parse("ok", signature("ok"), SECRET));
        assertEquals("INVALID_PAYLOAD", e.getErrorCode());
        assertThrows(WebhookSignatureException.class, () -> Webhook.parse("42", signature("42"), SECRET));
    }
}
