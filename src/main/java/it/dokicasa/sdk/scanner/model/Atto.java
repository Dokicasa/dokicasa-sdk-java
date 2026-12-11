// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import it.dokicasa.sdk.scanner.enums.NotaStatus;
import java.util.List;

/**
 * Un atto letto in visura storica.
 *
 * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.
 */
public final class Atto extends AbstractModel {
    private Atto(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON dell'API. */
    public static Atto of(JsonNode raw) {
        return new Atto(raw);
    }

    /** key */
    public String key() {
        return str("key");
    }

    /** Data dell'atto (GG/MM/AAAA) */
    public String date() {
        return str("date");
    }

    /** month */
    public Long month() {
        return integer("month");
    }

    /** year */
    public Long year() {
        return integer("year");
    }

    /** notary */
    public String notary() {
        return str("notary");
    }

    /** notary seat */
    public String notarySeat() {
        return str("notary_seat");
    }

    /** repertorio */
    public String repertorio() {
        return str("repertorio");
    }

    /** Es. COMPRAVENDITA */
    public String description() {
        return str("description");
    }

    /** is sale */
    public boolean isSale() {
        return Boolean.TRUE.equals(bool("is_sale"));
    }

    /** registro particolare */
    public String registroParticolare() {
        return str("registro_particolare");
    }

    /** anno registro */
    public String annoRegistro() {
        return str("anno_registro");
    }

    /** conservatoria */
    public String conservatoria() {
        return str("conservatoria");
    }

    /** Data di registrazione (GG/MM/AAAA) */
    public String recordedAt() {
        return str("recorded_at");
    }

    /** deed_date o recorded_date */
    public String matchedOn() {
        return str("matched_on");
    }

    /** subalterni */
    public List<String> subalterni() {
        return stringList("subalterni");
    }

    /** visura request id */
    public Long visuraRequestId() {
        return integer("visura_request_id");
    }

    /** nota request id */
    public Long notaRequestId() {
        return integer("nota_request_id");
    }

    /** nota status */
    public NotaStatus notaStatus() {
        return enumValue(NotaStatus.class, "nota_status");
    }

    /** pdf path */
    public String pdfPath() {
        return str("pdf_path");
    }
}
