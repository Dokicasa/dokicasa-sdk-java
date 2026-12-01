// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * Risultato dei documenti PDF (visure, ispezioni, note, mappe, elaborati).
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class PdfResult extends AbstractModel {
    private PdfResult(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static PdfResult of(JsonNode raw) {
        return new PdfResult(raw);
    }

    /** request id */
    public String requestId() {
        return str("request_id");
    }

    /** URL del PDF (da scaricare con l'API key) */
    public String pdfPath() {
        return str("pdf_path");
    }

    /** Esito negativo: nessuna formalita' trovata */
    public boolean isNotaNegativa() {
        return Boolean.TRUE.equals(bool("is_nota_negativa"));
    }

    /** is empty */
    public boolean isEmpty() {
        return Boolean.TRUE.equals(bool("is_empty"));
    }

    /** needs selection */
    public boolean needsSelection() {
        return Boolean.TRUE.equals(bool("needs_selection"));
    }
}
