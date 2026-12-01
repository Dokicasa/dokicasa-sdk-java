// Annullare un'attesa (es. l'utente chiude la pagina, il job ha poco tempo) e riprenderla dopo:
// la ricerca va avanti lato server

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.CancellationToken;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.exception.AbortException;

import java.util.concurrent.ThreadLocalRandom;

public class AnnullamentoERipresa {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();
        long id = dk.scanner().create("elenco-immobili", Params.of("comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)), "search_catasto_type", "F"))
                .get("scanner_request_id").asLong();

        // annulla dopo mezzo secondo (in un'app vera: un flag in cache, la chiusura della pagina...)
        long start = System.currentTimeMillis();
        CancellationToken token = new CancellationToken(() -> System.currentTimeMillis() - start > 500);
        try {
            dk.scanner().waitFor(id, ScanOptions.builder().cancellation(token).build());
        } catch (AbortException e) {
            System.out.println("Attesa annullata, la ricerca continua...");
        }
        // in alternativa: onProgressWhile(p -> continua), false = smetti di aspettare

        JsonNode fine = dk.scanner().waitFor(id, ScanOptions.builder().timeoutMs(5 * 60_000).build());
        System.out.println("ripresa e conclusa: #" + id + " " + fine.path("status").asText());
    }
}
