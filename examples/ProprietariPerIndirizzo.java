// with_owners: ricerca per indirizzo (list-addresses) con i proprietari accanto a ogni unita'.
// Primo passo senza address_value (indirizzi candidati), secondo passo con address_value e with_owners.

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.OwnersLookup;
import it.dokicasa.sdk.Params;
import it.dokicasa.sdk.ScanOptions;
import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.UnitWithOwners;

import java.util.Iterator;
import java.util.Map;
import java.util.stream.Collectors;

public class ProprietariPerIndirizzo {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        Params via = Params.of("indirizzo", "Via Roma", "comune", "Torino", "provincia", "TO", "search_catasto_type", "F");
        JsonNode candidati = dk.scanner().run(ScanType.LIST_ADDRESSES, via);
        Iterator<Map.Entry<String, JsonNode>> indirizzi = candidati.path("result").path("addresses").properties().iterator();
        if (!indirizzi.hasNext()) {
            System.out.println("Nessun indirizzo trovato");
            return;
        }
        String addressValue = indirizzi.next().getKey();

        // run() aspetta anche i proprietari: dopo SUCCESS continua finche' owners_lookup e' finale
        JsonNode req = dk.scanner().run(ScanType.LIST_ADDRESSES,
                via.merge(Params.of("address_value", addressValue, "numero_civico", "10",
                        "with_owners", true, "owners_max_units", 80)),
                ScanOptions.builder().onProgress(p -> System.out.println("  " + p)).build());

        OwnersLookup owners = dk.scanner().ownersLookup(req).orElse(null);
        if (owners == null) {
            System.out.println("Nessuna ricerca dei proprietari (il server non ha messo owners_lookup)");
        } else if (owners.isDone()) {
            System.out.println(owners.done() + " unita' con i proprietari, " + owners.reused() + " gia' vostre, " + owners.failed() + " non trovate");
        } else {
            // TOO_MANY_UNITS, INSUFFICIENT_FUNDS, NO_UNITS: la ricerca e' riuscita, mancano solo i proprietari
            System.out.println("Proprietari non cercati (" + owners.status() + "): " + owners.error());
        }

        for (UnitWithOwners u : dk.scanner().unitsWithOwners(req.get("id").asLong())) {
            String nomi = u.owners().stream().map(o -> o.path("nome").asText(o.toString())).collect(Collectors.joining(", "));
            System.out.println(" - unita' " + u.unit().path("id") + ": " + (nomi.isEmpty() ? "nessun proprietario" : nomi));
        }
    }
}
