// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import java.util.List;

/**
 * Intestatari (proprietari) di un'unita' immobiliare.
 *
 * <p>POST /api/scanner/intestatari-catasto
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(IntestatariCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45").searchCatastoType(CatastoType.FABBRICATI).build());
 * }</pre>
 */
public final class IntestatariCatasto extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "true", CatastoType.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre", null, null, null, null, null, null),
            ParamDef.of("sezione", Kind.STRING, "false", null, null, "^[A-Za-z0-9]{1,3}$", "Sezione: fino a 3 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("sezione_comune", Kind.STRING, "false", null, null, "^[A-Za-z0-9]{1,10}$", "Sezione del comune: fino a 10 caratteri, lettere o cifre", null, null, null, null, null, null)
    );

    private IntestatariCatasto(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code provincia}, {@code foglio}, {@code particella}, {@code searchCatastoType}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static IntestatariCatasto fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.INTESTATARI_CATASTO;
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

    /** Fabbricati o terreni */
    public CatastoType searchCatastoType() {
        return (CatastoType) value("search_catasto_type");
    }

    /** Subalterno */
    public String subalterno() {
        return (String) value("subalterno");
    }

    /** Sezione censuaria, per i comuni divisi in sezioni */
    public String sezione() {
        return (String) value("sezione");
    }

    /** Sezione del comune, per i comuni divisi in sezioni */
    public String sezioneComune() {
        return (String) value("sezione_comune");
    }

    /** Builder di {@link IntestatariCatasto}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, IntestatariCatasto> {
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

        /** Fabbricati o terreni */
        public Builder searchCatastoType(CatastoType searchCatastoType) {
            return set("search_catasto_type", searchCatastoType);
        }

        /** Fabbricati o terreni, come stringa ("F" o minuscolo). */
        public Builder searchCatastoType(String searchCatastoType) {
            return setEnum("search_catasto_type", CatastoType.class, searchCatastoType);
        }

        /** Subalterno */
        public Builder subalterno(String subalterno) {
            return set("subalterno", subalterno);
        }

        /** Sezione censuaria, per i comuni divisi in sezioni */
        public Builder sezione(String sezione) {
            return set("sezione", sezione);
        }

        /** Sezione del comune, per i comuni divisi in sezioni */
        public Builder sezioneComune(String sezioneComune) {
            return set("sezione_comune", sezioneComune);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected IntestatariCatasto create() {
            return new IntestatariCatasto(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.INTESTATARI_CATASTO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
