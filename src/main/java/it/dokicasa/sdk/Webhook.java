package it.dokicasa.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.exception.WebhookSignatureException;
import it.dokicasa.sdk.internal.Json;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Optional;

/**
 * Verifica dei webhook e delle callback di DokiCasa: l'header {@code Signature} e' l'HMAC-SHA256
 * (esadecimale) del corpo grezzo della richiesta, con chiave la API key del destinatario.
 * Va calcolato sui byte cosi' come arrivano, prima di decodificare il JSON.
 *
 * <pre>{@code
 * // Spring Boot
 * @PostMapping("/dokicasa")
 * ResponseEntity<String> hook(@RequestBody byte[] body, @RequestHeader(value = "Signature", required = false) String signature) {
 *     JsonNode event = Webhook.parse(body, signature, apiKey);
 *     ...
 * }
 * }</pre>
 *
 * <p>Ricerche con {@code with_owners}: arrivano due webhook allo stesso URL, con la stessa firma.
 * Il primo ({@code event} = scanner_completed) a ricerca finita, con {@code next_webhook} che
 * annuncia il secondo; il secondo ({@code event} = owners_lookup_completed) quando i proprietari
 * sono pronti. Senza {@code with_owners} il corpo resta {@code {"scanner_request": {...}}}, senza
 * {@code event}.
 */
public final class Webhook {
    /** Nome dell'header con la firma. */
    public static final String SIGNATURE_HEADER = "Signature";
    /** Ricerca conclusa (primo webhook; anche il formato senza {@code event}). */
    public static final String EVENT_SCANNER_COMPLETED = "scanner_completed";
    /** Proprietari pronti (secondo webhook, solo con {@code with_owners}). */
    public static final String EVENT_OWNERS_LOOKUP_COMPLETED = "owners_lookup_completed";

    private Webhook() {
    }

    /**
     * true se la firma corrisponde al corpo. Mai eccezioni: corpo, firma o segreto mancanti = false.
     * Il confronto e' a tempo costante.
     *
     * @param body      corpo grezzo, byte per byte come arrivato
     * @param signature valore dell'header Signature
     * @param secret    la tua API key
     */
    public static boolean verify(byte[] body, String signature, String secret) {
        if (body == null || signature == null || signature.trim().isEmpty() || secret == null || secret.isEmpty()) {
            return false;
        }
        String expected = hmacSha256Hex(body, secret);
        String given = signature.trim().toLowerCase(Locale.ROOT);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII), given.getBytes(StandardCharsets.UTF_8));
    }

    /** Come {@link #verify(byte[], String, String)} con il corpo come testo UTF-8. */
    public static boolean verify(String body, String signature, String secret) {
        return body != null && verify(body.getBytes(StandardCharsets.UTF_8), signature, secret);
    }

    /**
     * Come verify() ma restituisce il JSON gia' decodificato.
     *
     * @throws WebhookSignatureException firma non valida ({@code INVALID_SIGNATURE}) o corpo non
     *                                   JSON ({@code INVALID_PAYLOAD})
     */
    public static JsonNode parse(byte[] body, String signature, String secret) {
        if (!verify(body, signature, secret)) {
            throw new WebhookSignatureException();
        }
        JsonNode data;
        try {
            data = Json.decode(new String(body, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new WebhookSignatureException("Corpo del webhook non JSON", "INVALID_PAYLOAD");
        }
        if (data == null || !data.isContainerNode()) {
            throw new WebhookSignatureException("Corpo del webhook non JSON", "INVALID_PAYLOAD");
        }
        return data;
    }

    /** Come {@link #parse(byte[], String, String)} con il corpo come testo UTF-8. */
    public static JsonNode parse(String body, String signature, String secret) {
        return parse(body == null ? null : body.getBytes(StandardCharsets.UTF_8), signature, secret);
    }

    /** Firma attesa per un corpo: HMAC-SHA256 esadecimale minuscolo (utile nei test). */
    public static String sign(byte[] body, String secret) {
        return hmacSha256Hex(body, secret);
    }

    /** Firma attesa per un corpo testuale UTF-8. */
    public static String sign(String body, String secret) {
        return hmacSha256Hex(body.getBytes(StandardCharsets.UTF_8), secret);
    }

    /**
     * Tipo di evento di un webhook gia' decodificato: il campo {@code event}, oppure
     * scanner_completed per il formato senza {@code event} ({@code {"scanner_request": {...}}}).
     * Vuoto se il corpo non e' un webhook di ricerca.
     */
    public static Optional<String> eventType(JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            return Optional.empty();
        }
        JsonNode event = payload.get("event");
        if (event != null && event.isTextual() && !event.asText().isEmpty()) {
            return Optional.of(event.asText());
        }
        JsonNode request = payload.get("scanner_request");
        return request != null && request.isObject() ? Optional.of(EVENT_SCANNER_COMPLETED) : Optional.empty();
    }

    /** La richiesta scanner contenuta nel webhook ({@code scanner_request}). */
    public static Optional<JsonNode> scannerRequest(JsonNode payload) {
        JsonNode request = payload != null && payload.isObject() ? payload.get("scanner_request") : null;
        return request != null && request.isObject() ? Optional.of(request) : Optional.empty();
    }

    /**
     * Stato dei proprietari ({@code scanner_request.owners_lookup}); vuoto se la ricerca non aveva
     * {@code with_owners}.
     */
    public static Optional<OwnersLookup> ownersLookup(JsonNode payload) {
        return scannerRequest(payload).flatMap(OwnersLookup::from);
    }

    /**
     * true se e' il secondo webhook: i proprietari di ogni unita' sono pronti (o la loro ricerca
     * si e' chiusa: vedi {@code ownersLookup(...).status()}).
     */
    public static boolean isOwnersLookupCompleted(JsonNode payload) {
        return eventType(payload).map(EVENT_OWNERS_LOOKUP_COMPLETED::equals).orElse(false);
    }

    /**
     * true se e' il primo webhook di una ricerca con {@code with_owners} e ne arrivera' un secondo
     * (owners_lookup_completed) con i proprietari.
     */
    public static boolean expectsOwnersWebhook(JsonNode payload) {
        if (!eventType(payload).map(EVENT_SCANNER_COMPLETED::equals).orElse(false)) {
            return false;
        }
        JsonNode next = payload.get("next_webhook");
        if (next != null && next.isObject() && next.get("event") != null
                && EVENT_OWNERS_LOOKUP_COMPLETED.equals(next.get("event").asText())) {
            return true;
        }
        return ownersLookup(payload).map(owners -> !owners.isFinal()).orElse(false);
    }

    private static String hmacSha256Hex(byte[] body, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal(body);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 non disponibile", e);
        }
    }
}
