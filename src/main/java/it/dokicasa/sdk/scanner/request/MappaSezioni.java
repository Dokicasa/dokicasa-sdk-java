// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import java.util.List;

/**
 * Sezioni di un comune e in quale cade la particella (gratuita).
 *
 * <p>POST /api/scanner/mappa-sezioni
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(MappaSezioni.builder().comune("Roma").provincia("RM").foglio("123").particella("45").build());
 * }</pre>
 */
public final class MappaSezioni extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre", null, null, null, null, null, null)
    );

    private MappaSezioni(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code provincia}, {@code foglio}, {@code particella}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static MappaSezioni fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.MAPPA_SEZIONI;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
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

    /** Subalterno */
    public String subalterno() {
        return (String) value("subalterno");
    }

    /** Builder di {@link MappaSezioni}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, MappaSezioni> {
        private Builder() {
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

        /** Subalterno */
        public Builder subalterno(String subalterno) {
            return set("subalterno", subalterno);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected MappaSezioni create() {
            return new MappaSezioni(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.MAPPA_SEZIONI;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
