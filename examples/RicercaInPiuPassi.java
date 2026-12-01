// Ricerche in piu' passi: prima le scelte, poi si rilancia la stessa richiesta con il valore scelto

import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.exception.ScanFailedException;
import it.dokicasa.sdk.scanner.model.Person;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.request.ImmobiliByName;
import it.dokicasa.sdk.scanner.request.ListAddresses;

import java.util.Map;

public class RicercaInPiuPassi {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        // Ricerca per indirizzo: passo 1 le vie che somigliano, passo 2 le unita' della via scelta
        ListAddresses cerca = ListAddresses.builder().indirizzo("Via Guglielmo Marconi").comune("Monsummano Terme").provincia("PT").build();
        Map<String, String> vie = dk.scanner().run(cerca).addresses();
        System.out.println(vie.size() + " vie: " + vie.values());
        if (!vie.isEmpty()) {
            String scelta = vie.keySet().iterator().next();
            ScannerRequest via = dk.scanner().run(cerca.toBuilder().addressValue(scelta).build());
            int count = 0;
            for (var unit : dk.scanner().units(via)) {
                count++;
            }
            System.out.println(count + " unita' in " + vie.get(scelta).trim());
        }

        // Immobili da nome e cognome: passo 1 gli omonimi fra cui scegliere. Con un nome molto
        // comune Sister risponde "troppi risultati": ERROR con details TOO_MANY_RESULTS, non si paga.
        ImmobiliByName persona = ImmobiliByName.builder().firstName("Mario").lastName("Rossi").build();
        ScannerRequest passo1;
        try {
            passo1 = dk.scanner().run(persona);
        } catch (ScanFailedException e) {
            if ("TOO_MANY_RESULTS".equals(e.getRequest().path("details").asText())) {
                System.out.println("troppi omonimi per " + persona.firstName() + " " + persona.lastName()
                        + ": serve un nome meno comune o il codice fiscale (TaxData)");
                return;
            }
            throw e;
        }
        if (passo1.needsSelection()) {
            for (Person omonimo : passo1.choices()) {
                System.out.printf("  %s %s nato il %s a %s%n", omonimo.cognome(), omonimo.nome(), omonimo.dataNascita(), omonimo.luogoNascita());
            }
            Person scelta = passo1.choices().get(0);
            // value() va rimandato identico: l'SDK non lo tocca
            ScannerRequest passo2 = dk.scanner().run(persona.toBuilder().selectedValue(scelta.value()).build());
            int count = 0;
            for (var unit : dk.scanner().units(passo2)) {
                count++;
            }
            System.out.println(count + " immobili di " + scelta.cognome() + " " + scelta.nome());
        }
    }
}
