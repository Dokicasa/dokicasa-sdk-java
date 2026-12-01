// Riceve i webhook delle ricerche e ne verifica la firma (HMAC-SHA256 con la tua API key).
// Usa solo il server HTTP del JDK; la versione Spring Boot e' nel README.
// Poi passa "webhook" => "https://<tuo-host>/dokicasa" nella creazione della ricerca.

import com.fasterxml.jackson.databind.JsonNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import it.dokicasa.sdk.OwnersLookup;
import it.dokicasa.sdk.Webhook;
import it.dokicasa.sdk.exception.WebhookSignatureException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class WebhookServer {
    public static void main(String[] args) throws IOException {
        String secret = System.getenv("DOKICASA_API_KEY");
        HttpServer server = HttpServer.create(new InetSocketAddress(8787), 0);
        server.createContext("/dokicasa", exchange -> handle(exchange, secret));
        server.start();
        System.out.println("In ascolto su http://localhost:8787/dokicasa");
    }

    static void handle(HttpExchange ex, String secret) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            reply(ex, 404, "");
            return;
        }
        // corpo GREZZO, prima di decodificare il JSON: la firma e' calcolata su questi byte
        byte[] body = ex.getRequestBody().readAllBytes();
        JsonNode evento;
        try {
            evento = Webhook.parse(body, ex.getRequestHeaders().getFirst(Webhook.SIGNATURE_HEADER), secret);
        } catch (WebhookSignatureException e) {
            System.err.println("webhook rifiutato: " + e.getMessage());
            reply(ex, 401, "");
            return;
        }

        // "webhook" manda { scanner_request: {...} }, "callback" la richiesta compatta
        JsonNode richiesta = Webhook.scannerRequest(evento).orElse(evento);
        if (Webhook.isOwnersLookupCompleted(evento)) {
            String stato = Webhook.ownersLookup(evento).map(OwnersLookup::status).orElse("?");
            System.out.println("proprietari pronti per la ricerca #" + richiesta.path("id") + " (" + stato + ")");
        } else if (Webhook.expectsOwnersWebhook(evento)) {
            System.out.println("ricerca #" + richiesta.path("id") + " pronta, i proprietari arriveranno col prossimo webhook");
        } else {
            System.out.println("ricerca #" + richiesta.path("id") + " " + richiesta.path("status").asText());
        }

        // rispondi 2xx anche ai doppioni (stesso id): l'invio viene ritentato sugli errori di rete
        reply(ex, 200, "ok");
    }

    static void reply(HttpExchange ex, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
