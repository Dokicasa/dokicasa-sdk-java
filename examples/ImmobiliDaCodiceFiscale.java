// Immobili di un codice fiscale e intestatari di un'unita', con i modelli tipizzati

import it.dokicasa.sdk.DokicasaClient;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import it.dokicasa.sdk.scanner.model.Owner;
import it.dokicasa.sdk.scanner.model.ScannerRequest;
import it.dokicasa.sdk.scanner.model.Unit;
import it.dokicasa.sdk.scanner.request.IntestatariCatasto;
import it.dokicasa.sdk.scanner.request.TaxData;

import java.util.concurrent.ThreadLocalRandom;

public class ImmobiliDaCodiceFiscale {
    public static void main(String[] args) {
        DokicasaClient dk = DokicasaClient.builder()
                .environment(System.getenv().getOrDefault("DOKICASA_ENV", "sandbox"))
                .build();

        ScannerRequest soggetto = dk.scanner().run(TaxData.builder().taxCode("RSSMRA80A01H501U").build());
        int count = 0;
        for (Unit unit : dk.scanner().units(soggetto)) {
            count++;
            System.out.printf("  %s, %s %s, categoria %s, rendita %s%n",
                    unit.cadastralReference(), unit.comune(), unit.indirizzo(), unit.categoria(), unit.rendita());
        }
        System.out.println(count + " immobili per il codice fiscale"
                + (count == 0 ? " (in sandbox i codici fiscali non hanno immobili di esempio: le partite IVA si)" : ""));

        ScannerRequest intestatari = dk.scanner().run(IntestatariCatasto.builder()
                .comune("Roma").provincia("RM").foglio("123")
                .particella(String.valueOf(ThreadLocalRandom.current().nextInt(100, 9100)))
                .searchCatastoType(CatastoType.FABBRICATI)
                .subalterno("5")
                .build());
        for (Owner owner : intestatari.owners()) {
            System.out.printf("  %s (%s) %s %s%n", owner.nomeCognome(), owner.codiceFiscale(), owner.quota(), owner.titolarita());
        }
        System.out.println(intestatari.owners().size() + " intestatari");
    }
}
