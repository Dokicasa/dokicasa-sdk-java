// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigDecimal;
import java.util.List;

/**
 * Accessori di {@link Unit}: Unita' immobiliare (riga dei risultati).
 * Generata dalla specifica; i metodi comodi stanno in {@link Unit}.
 */
public abstract class UnitFields extends AbstractModel {
    UnitFields(JsonNode raw) {
        super(raw);
    }

    /** foglio */
    public String foglio() {
        return str("foglio");
    }

    /** particella */
    public String particella() {
        return str("particella");
    }

    /** subalterno */
    public String subalterno() {
        return str("subalterno");
    }

    /** sezione */
    public String sezione() {
        return str("sezione");
    }

    /** sezione comune */
    public String sezioneComune() {
        return str("sezione_comune");
    }

    /** comune */
    public String comune() {
        return str("comune");
    }

    /** provincia */
    public String provincia() {
        return str("provincia");
    }

    /** codice belfiore */
    public String codiceBelfiore() {
        return str("codice_belfiore");
    }

    /** indirizzo */
    public String indirizzo() {
        return str("indirizzo");
    }

    /** numero civico */
    public String numeroCivico() {
        return str("numero_civico");
    }

    /** scala */
    public String scala() {
        return str("scala");
    }

    /** piano */
    public String piano() {
        return str("piano");
    }

    /** interno */
    public String interno() {
        return str("interno");
    }

    /** F fabbricati, T terreni */
    public String catasto() {
        return str("catasto");
    }

    /** zona cens */
    public String zonaCens() {
        return str("zona_cens");
    }

    /** Categoria catastale (es. A/2) */
    public String categoria() {
        return str("categoria");
    }

    /** classe */
    public String classe() {
        return str("classe");
    }

    /** consistenza */
    public String consistenza() {
        return str("consistenza");
    }

    /** Rendita in euro (accetta anche 1239,50) */
    public BigDecimal rendita() {
        return decimal("rendita");
    }

    /** "soppressa" se l'unita' non esiste piu' */
    public String partita() {
        return str("partita");
    }

    /** qualita */
    public String qualita() {
        return str("qualita");
    }

    /** reddito dominicale */
    public BigDecimal redditoDominicale() {
        return decimal("reddito_dominicale");
    }

    /** reddito agrario */
    public BigDecimal redditoAgrario() {
        return decimal("reddito_agrario");
    }

    /** Proprietari, se cercati (with_owners) */
    public List<UnitOwner> owners() {
        return listOf(UnitOwner::of, "immobile.soggetti", "intestatari");
    }
}
