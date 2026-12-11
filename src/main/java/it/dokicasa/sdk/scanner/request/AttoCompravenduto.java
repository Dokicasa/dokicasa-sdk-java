// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.Tipologia;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Ricerca dell'atto di una compravendita da mese, anno e particella (visure storiche dei subalterni, poi la nota di trascrizione). Prezzo fisso a ricerca.
 *
 * <p>POST /api/scanner/atto-compravenduto
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(AttoCompravenduto.builder().month(7).year(2026).comune("Roma").provincia("RM").foglio("123").particella("45").build());
 * }</pre>
 */
public final class AttoCompravenduto extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("month", Kind.INTEGER, "true", null, null, null, null, null, null, 1, 12, null, null),
            ParamDef.of("year", Kind.INTEGER, "true", null, null, null, null, null, null, 1970, null, null, null),
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, 120, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("sezione", Kind.STRING, "false", null, null, null, null, null, 10, null, null, null, null),
            ParamDef.of("sezione_comune", Kind.STRING, "false", null, null, "^[A-Za-z0-9]{1,10}$", "Sezione del comune: fino a 10 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("subalterni", Kind.LIST, "false", null, null, "^[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre", null, null, null, null, Kind.STRING, 60),
            ParamDef.of("other_units", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("include_note", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("categoria", Kind.STRING, "false", null, null, "^[A-Fa-f]\\s*/?\\s*0*[0-9]{1,2}$", "Categoria catastale: A/2, A02 o A2", null, 6, null, null, null, null),
            ParamDef.of("tipologia", Kind.ENUM, "false", Tipologia.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("classe", Kind.STRING, "false", null, null, null, null, null, 4, null, null, null, null),
            ParamDef.of("vani", Kind.NUMBER, "false", null, null, null, null, null, null, 0.5, 100, null, null),
            ParamDef.of("superficie", Kind.NUMBER, "false", null, null, null, null, null, null, 1, 100000, null, null),
            ParamDef.of("rendita", Kind.NUMBER, "false", null, null, null, null, null, null, 0.01, null, null, null),
            ParamDef.of("prezzo", Kind.NUMBER, "false", null, null, null, null, null, null, 1, null, null, null),
            ParamDef.of("indirizzo", Kind.STRING, "false", null, null, null, null, null, 150, null, null, null, null),
            ParamDef.of("civico", Kind.STRING, "false", null, null, null, null, null, 10, null, null, null, null),
            ParamDef.of("scala", Kind.STRING, "false", null, null, null, null, null, 10, null, null, null, null),
            ParamDef.of("piano", Kind.STRING, "false", null, null, null, null, null, 10, null, null, null, null),
            ParamDef.of("interno", Kind.STRING, "false", null, null, null, null, null, 10, null, null, null, null)
    );

    private AttoCompravenduto(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code month}, {@code year}, {@code comune}, {@code provincia}, {@code foglio}, {@code particella}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static AttoCompravenduto fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.ATTO_COMPRAVENDUTO;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Mese della vendita (1-12) */
    public Integer month() {
        return (Integer) value("month");
    }

    /** Anno della vendita */
    public Integer year() {
        return (Integer) value("year");
    }

    /** Comune: nome, codice ISTAT o codice catastale (es. H501) */
    public String comune() {
        return (String) value("comune");
    }

    /** Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Foglio */
    public String foglio() {
        return (String) value("foglio");
    }

    /** Particella */
    public String particella() {
        return (String) value("particella");
    }

    /** Sezione */
    public String sezione() {
        return (String) value("sezione");
    }

    /** Sezione urbana (es. Napoli, Genova) */
    public String sezioneComune() {
        return (String) value("sezione_comune");
    }

    /** Subalterni da controllare, nell'ordine in cui leggerli. Senza, si leggono tutti quelli della particella */
    @SuppressWarnings("unchecked")
    public List<String> subalterni() {
        return (List<String>) value("subalterni");
    }

    /** Solo con subalterni: se l'atto non e' tra quelli, prosegue con gli altri della particella */
    public Boolean otherUnits() {
        return (Boolean) value("other_units");
    }

    /** Con false si ferma agli estremi letti in visura e non scarica la nota (pdf_path null) */
    public Boolean includeNote() {
        return (Boolean) value("include_note");
    }

    /** Dati della vendita, tutti facoltativi: fanno leggere prima i subalterni piu' simili, nessuno viene escluso. Categoria catastale: A/2, A02 o A2 */
    public String categoria() {
        return (String) value("categoria");
    }

    /** In alternativa alla categoria, se non la si conosce */
    public Tipologia tipologia() {
        return (Tipologia) value("tipologia");
    }

    /** Classe catastale */
    public String classe() {
        return (String) value("classe");
    }

    /** Consistenza in vani catastali */
    public BigDecimal vani() {
        return (BigDecimal) value("vani");
    }

    /** Superficie in mq */
    public BigDecimal superficie() {
        return (BigDecimal) value("superficie");
    }

    /** Rendita catastale in euro */
    public BigDecimal rendita() {
        return (BigDecimal) value("rendita");
    }

    /** Prezzo della vendita: distingue box e cantine dalle abitazioni quando mancano categoria e tipologia */
    public BigDecimal prezzo() {
        return (BigDecimal) value("prezzo");
    }

    /** Indirizzo */
    public String indirizzo() {
        return (String) value("indirizzo");
    }

    /** Numero civico */
    public String civico() {
        return (String) value("civico");
    }

    /** Scala */
    public String scala() {
        return (String) value("scala");
    }

    /** Piano: T per terra, S1 per primo interrato */
    public String piano() {
        return (String) value("piano");
    }

    /** Interno */
    public String interno() {
        return (String) value("interno");
    }

    /** Builder di {@link AttoCompravenduto}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, AttoCompravenduto> {
        private Builder() {
        }

        /** Mese della vendita (1-12) */
        public Builder month(Integer month) {
            return set("month", month);
        }

        /** Anno della vendita */
        public Builder year(Integer year) {
            return set("year", year);
        }

        /** Comune: nome, codice ISTAT o codice catastale (es. H501) */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Foglio */
        public Builder foglio(String foglio) {
            return set("foglio", foglio);
        }

        /** Particella */
        public Builder particella(String particella) {
            return set("particella", particella);
        }

        /** Sezione */
        public Builder sezione(String sezione) {
            return set("sezione", sezione);
        }

        /** Sezione urbana (es. Napoli, Genova) */
        public Builder sezioneComune(String sezioneComune) {
            return set("sezione_comune", sezioneComune);
        }

        /** Subalterni da controllare, nell'ordine in cui leggerli. Senza, si leggono tutti quelli della particella */
        public Builder subalterni(List<String> subalterni) {
            return set("subalterni", subalterni);
        }

        /** Subalterni da controllare, nell'ordine in cui leggerli. Senza, si leggono tutti quelli della particella */
        public Builder subalterni(String... subalterni) {
            return set("subalterni", subalterni == null ? null : java.util.Arrays.asList(subalterni));
        }

        /** Solo con subalterni: se l'atto non e' tra quelli, prosegue con gli altri della particella */
        public Builder otherUnits(Boolean otherUnits) {
            return set("other_units", otherUnits);
        }

        /** Con false si ferma agli estremi letti in visura e non scarica la nota (pdf_path null) */
        public Builder includeNote(Boolean includeNote) {
            return set("include_note", includeNote);
        }

        /** Dati della vendita, tutti facoltativi: fanno leggere prima i subalterni piu' simili, nessuno viene escluso. Categoria catastale: A/2, A02 o A2 */
        public Builder categoria(String categoria) {
            return set("categoria", categoria);
        }

        /** In alternativa alla categoria, se non la si conosce */
        public Builder tipologia(Tipologia tipologia) {
            return set("tipologia", tipologia);
        }

        /** In alternativa alla categoria, se non la si conosce, come stringa ("appartamento" o minuscolo). */
        public Builder tipologia(String tipologia) {
            return setEnum("tipologia", Tipologia.class, tipologia);
        }

        /** Classe catastale */
        public Builder classe(String classe) {
            return set("classe", classe);
        }

        /** Consistenza in vani catastali */
        public Builder vani(BigDecimal vani) {
            return set("vani", vani);
        }

        /** Consistenza in vani catastali */
        public Builder vani(double vani) {
            return set("vani", BigDecimal.valueOf(vani));
        }

        /** Superficie in mq */
        public Builder superficie(BigDecimal superficie) {
            return set("superficie", superficie);
        }

        /** Superficie in mq */
        public Builder superficie(double superficie) {
            return set("superficie", BigDecimal.valueOf(superficie));
        }

        /** Rendita catastale in euro */
        public Builder rendita(BigDecimal rendita) {
            return set("rendita", rendita);
        }

        /** Rendita catastale in euro */
        public Builder rendita(double rendita) {
            return set("rendita", BigDecimal.valueOf(rendita));
        }

        /** Prezzo della vendita: distingue box e cantine dalle abitazioni quando mancano categoria e tipologia */
        public Builder prezzo(BigDecimal prezzo) {
            return set("prezzo", prezzo);
        }

        /** Prezzo della vendita: distingue box e cantine dalle abitazioni quando mancano categoria e tipologia */
        public Builder prezzo(double prezzo) {
            return set("prezzo", BigDecimal.valueOf(prezzo));
        }

        /** Indirizzo */
        public Builder indirizzo(String indirizzo) {
            return set("indirizzo", indirizzo);
        }

        /** Numero civico */
        public Builder civico(String civico) {
            return set("civico", civico);
        }

        /** Scala */
        public Builder scala(String scala) {
            return set("scala", scala);
        }

        /** Piano: T per terra, S1 per primo interrato */
        public Builder piano(String piano) {
            return set("piano", piano);
        }

        /** Interno */
        public Builder interno(String interno) {
            return set("interno", interno);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected AttoCompravenduto create() {
            return new AttoCompravenduto(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.ATTO_COMPRAVENDUTO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }

        @Override
        protected Set<String> omittedCommon() {
            return Set.of("force_refresh");
        }
    }
}
