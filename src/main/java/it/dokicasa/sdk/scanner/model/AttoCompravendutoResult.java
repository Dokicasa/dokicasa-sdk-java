// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.scanner.enums.AttoStage;
import java.util.List;
import java.util.Map;

/**
 * Risultato di atto-compravenduto: avanzamento mentre gira, poi l'atto trovato.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class AttoCompravendutoResult extends AbstractModel {
    private AttoCompravendutoResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static AttoCompravendutoResult of(JsonNode raw) {
        return new AttoCompravendutoResult(raw);
    }

    /** stage */
    public AttoStage stage() {
        return enumValue(AttoStage.class, "stage");
    }

    /** true se nel mese c'e' un atto; null finche' la ricerca gira */
    public Boolean found() {
        return bool("found");
    }

    /** message */
    public String message() {
        return str("message");
    }

    /** Con status ERROR: NO_UNITS, TOO_MANY_UNITS, LISTING_FAILED, VISURE_FAILED, NOTA_FAILED, TIMEOUT */
    public String error() {
        return str("error");
    }

    /** units total */
    public long unitsTotal() {
        return integerOr(0L, "units_total");
    }

    /** units checked */
    public long unitsChecked() {
        return integerOr(0L, "units_checked");
    }

    /** Subalterno -&gt; stato della sua visura */
    public Map<String, AttoUnit> units() {
        return mapOf(AttoUnit::of, "units");
    }

    /** Dati della vendita usati per l'ordine dei subalterni */
    public List<String> rankedBy() {
        return stringList("ranked_by");
    }

    /** Atti del mese (chiave registro/anno), le compravendite per prime */
    public Map<String, Atto> atti() {
        return mapOf(Atto::of, "atti");
    }

    /** URL dell'atto (nota di trascrizione), da scaricare con l'API key */
    public String pdfPath() {
        return str("pdf_path");
    }

    /** request id */
    public String requestId() {
        return str("request_id");
    }

    /** is nota negativa */
    public boolean isNotaNegativa() {
        return Boolean.TRUE.equals(bool("is_nota_negativa"));
    }
}
