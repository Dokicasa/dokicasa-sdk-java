package it.dokicasa.sdk.scanner.model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.MissingNode;
import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.ScannerRequestStatus;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Una ricerca del Market Scanner, con il suo risultato.
 *
 * <p>Gli accessori dei campi ({@link #id()}, {@link #status()}, {@link #createdAt()}, ...) sono in
 * {@link ScannerRequestFields}, generata dalla specifica. Qui le letture comode del risultato, una
 * per famiglia di tipi: il campo {@code result} dell'API cambia forma a seconda del tipo, ogni
 * metodo sa dove guardare e restituisce vuoto/null quando il risultato non e' di quella famiglia.
 */
public final class ScannerRequest extends ScannerRequestFields {

    private ScannerRequest(JsonNode raw) {
        super(raw);
    }

    /** Dal JSON di GET /api/scanner-request/{id}, di run() o di un webhook ({@code scanner_request}). */
    public static ScannerRequest of(JsonNode raw) {
        return new ScannerRequest(raw);
    }

    /** Il tipo di ricerca. Le ricerche tax-data l'API le salva come FISCAL_CODE o VAT_CODE: qui tornano TAX_DATA. */
    public ScanType scanType() {
        String type = type() == null ? "" : type().toLowerCase(Locale.ROOT);
        if (type.equals("fiscal_code") || type.equals("vat_code")) {
            return ScanType.TAX_DATA;
        }
        for (ScanType candidate : ScanType.values()) {
            if (candidate.value().equals(type)) {
                return candidate;
            }
        }
        return null;
    }

    /** Finita: completata, fallita o annullata. */
    public boolean isFinal() {
        return status() != null && status().isFinal();
    }

    public boolean isSuccessful() {
        return status() == ScannerRequestStatus.SUCCESS;
    }

    public boolean isFailed() {
        return status() == ScannerRequestStatus.ERROR || status() == ScannerRequestStatus.CANCELLED;
    }

    /**
     * Esito negativo: la ricerca e' andata a buon fine ma non c'e' niente (es. nessuna formalita',
     * nessun atto nel mese per atto-compravenduto).
     */
    public boolean isNegative() {
        PdfResult pdf = pdf();
        AttoCompravendutoResult atto = attoCompravenduto();
        return Boolean.TRUE.equals(isEsitoNegativo()) || (pdf != null && pdf.isNotaNegativa())
                || (atto != null && isSuccessful() && Boolean.FALSE.equals(atto.found()));
    }

    /**
     * Il risultato di atto-compravenduto: mentre gira l'avanzamento ({@code stage()},
     * {@code unitsChecked()} su {@code unitsTotal()}, {@code found()} null), a fine ricerca gli
     * atti del mese e l'URL dell'atto ({@code pdfPath()}, da scaricare con
     * {@code dk.scanner().downloadDocument(ricerca, ...)}). Null per gli altri tipi.
     */
    public AttoCompravendutoResult attoCompravenduto() {
        JsonNode result = resultNode();
        boolean isAtto = scanType() == ScanType.ATTO_COMPRAVENDUTO || (result.has("stage") && result.has("units_total"));
        return isAtto && result.isObject() ? AttoCompravendutoResult.of(result) : null;
    }

    /** Il documento delle ricerche che rendono un PDF (visure, ispezioni, note, mappe, elaborati). */
    public PdfResult pdf() {
        JsonNode result = resultNode();
        boolean isPdf = result.has("pdf_path") || result.has("is_nota_negativa") || result.has("rows_immobili") || result.has("rows_telematiche");
        return isPdf ? PdfResult.of(result) : null;
    }

    /** URL del PDF, da scaricare con {@code dk.scanner().downloadDocument(...)}. */
    public String pdfUrl() {
        PdfResult pdf = pdf();
        return pdf == null ? null : pdf.pdfPath();
    }

    /**
     * La ricerca chiede di scegliere prima di andare avanti (omonimi di immobili-by-name,
     * particella cambiata nelle visure): rilanciarla con {@code selectedValue(scelta.value())}.
     */
    public boolean needsSelection() {
        return resultNode().path("needs_selection").asBoolean(false);
    }

    /** Le persone fra cui scegliere al passo 1 di immobili-by-name. Per visure, ispezioni e note vedi {@link #parcelChoices()}. */
    public List<Person> choices() {
        return UnitsResult.of(resultNode()).omonimi();
    }

    /**
     * Le scelte proposte da una visura, un'ispezione o una nota in piu' passi
     * ({@code enableMultiStep(true)}): gli immobili (rows_immobili) o le note telematiche
     * (rows_telematiche). Si rilancia la stessa richiesta con {@code selectedValue(scelta.value())}.
     */
    public List<Choice> parcelChoices() {
        PdfResult pdf = pdf();
        if (pdf == null) {
            return java.util.Collections.emptyList();
        }
        return pdf.rowsImmobili().isEmpty() ? pdf.rowsTelematiche() : pdf.rowsImmobili();
    }

    /** Le vie trovate al passo 1 di list-addresses: chiave (address_value) -> via. */
    public Map<String, String> addresses() {
        return UnitsResult.of(resultNode()).addresses();
    }

    /** Gli intestatari trovati da intestatari-catasto. */
    public List<Owner> owners() {
        return OwnersResult.of(resultNode()).intestatari();
    }

    /** Le persone trovate da search-fiscal-code. */
    public List<Person> people() {
        return PeopleResult.of(resultNode()).anagrafiche();
    }

    /** Le aziende trovate da search-company. */
    public List<Company> companies() {
        return CompaniesResult.of(resultNode()).anagrafiche();
    }

    /** Le sezioni del comune (mappa-sezioni, o un comune diviso in sezioni). */
    public SectionsResult sections() {
        JsonNode result = resultNode();
        return result.has("sezioni") ? SectionsResult.of(result) : null;
    }

    /**
     * Le unita' gia' dentro il risultato. Le ricerche di unita' in produzione le danno invece
     * pagina per pagina: per leggerle tutte usare {@code dk.scanner().units(ricerca)}, che guarda
     * in tutti e due i posti.
     */
    public List<Unit> inlineUnits() {
        return listOf(Unit::of, "result.immobili");
    }

    private JsonNode resultNode() {
        JsonNode result = result();
        return result != null && result.isObject() ? result : MissingNode.getInstance();
    }
}
