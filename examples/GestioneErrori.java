// Ogni caso di errore con la sua classe: cosa mostrare all'utente

import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.exception.AuthenticationException;
import it.dokicasa.sdk.exception.CensusInProgressException;
import it.dokicasa.sdk.exception.InsufficientFundsException;
import it.dokicasa.sdk.exception.PartnerPricingRequiredException;
import it.dokicasa.sdk.exception.RateLimitException;
import it.dokicasa.sdk.exception.ScanFailedException;
import it.dokicasa.sdk.exception.ServiceUnavailableException;
import it.dokicasa.sdk.exception.TimeoutException;
import it.dokicasa.sdk.exception.ValidationException;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class GestioneErrori {
    static String spiega(RuntimeException e) {
        if (e instanceof InsufficientFundsException) {
            InsufficientFundsException f = (InsufficientFundsException) e;
            return "Credito insufficiente: mancano " + f.missingAmount() + " euro. Ricarica: " + f.checkoutLink();
        }
        if (e instanceof ValidationException) {
            ValidationException v = (ValidationException) e;
            if (v.isDuplicate()) {
                return "Hai appena fatto la stessa ricerca: attendi il risultato";
            }
            return "Dati da correggere: " + v.fields().entrySet().stream()
                    .map((Map.Entry<String, List<String>> f) -> f.getKey() + " (" + f.getValue().get(0) + ")")
                    .collect(Collectors.joining(", "));
        }
        if (e instanceof CensusInProgressException) {
            return "C'e' gia' un censimento in corso";
        }
        if (e instanceof ServiceUnavailableException) {
            return "Il catasto e' momentaneamente non disponibile, riprova piu' tardi";
        }
        if (e instanceof RateLimitException) {
            Integer s = ((RateLimitException) e).retryAfterSeconds();
            return "Troppe richieste: riprova tra " + (s != null ? s : 60) + " secondi";
        }
        if (e instanceof PartnerPricingRequiredException) {
            return "Ricerca " + ((PartnerPricingRequiredException) e).scannerType() + " non abilitata sul tuo account";
        }
        if (e instanceof AuthenticationException) {
            return "API key non valida o scaduta";
        }
        if (e instanceof ScanFailedException) {
            return "Ricerca non riuscita (" + ((ScanFailedException) e).getRequest().path("details").asText("ERROR") + ")";
        }
        if (e instanceof TimeoutException) {
            return "La ricerca sta impiegando piu' del previsto: il risultato arrivera' comunque";
        }
        return "Errore inatteso: " + e.getMessage();
    }

    public static void main(String[] args) {
        String env = System.getenv().getOrDefault("DOKICASA_ENV", "sandbox");
        DokicasaClient dk = DokicasaClient.builder().environment(env).build();

        // 1. dati mancanti: ValidationException con i campi
        try {
            dk.scanner().create("visura-catasto", Params.of("comune", "Roma"));
        } catch (RuntimeException e) {
            System.out.println("1. " + spiega(e));
        }

        // 2. stessa ricerca due volte: doppione
        Params p = Params.of("comune", "Roma", "provincia", "RM", "foglio", "123",
                "particella", String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)), "subalterno", "1", "search_catasto_type", "F");
        dk.scanner().create("intestatari-catasto", p);
        try {
            dk.scanner().create("intestatari-catasto", p);
        } catch (RuntimeException e) {
            System.out.println("2. " + spiega(e));
        }

        // 3. API key sbagliata: AuthenticationException
        try {
            DokicasaClient.builder().apiKey("chiave-sbagliata").environment(env).build().account().wallet();
        } catch (RuntimeException e) {
            System.out.println("3. " + spiega(e));
        }

        // 4. attesa troppo corta: TimeoutException (la ricerca continua lato server)
        long id = dk.scanner().create("tax-data", Params.of("tax_code", "RSSMRA80A01H501U")).get("scanner_request_id").asLong();
        try {
            dk.scanner().waitFor(id, ScanOptions.builder().timeoutMs(500).build());
        } catch (RuntimeException e) {
            System.out.println("4. " + spiega(e));
        }
    }
}
