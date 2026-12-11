// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.CatastoType;
import java.util.List;

/**
 * Unita' immobiliari di una particella, con i dati catastali.
 *
 * <p>POST /api/scanner/catasto
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(Catasto.builder().comune("Roma").foglio("123").particella("45").searchCatastoType(CatastoType.FABBRICATI).build());
 * }</pre>
 */
public final class Catasto extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "true", CatastoType.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "false", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre", null, null, null, null, null, null),
            ParamDef.of("sezione", Kind.STRING, "false", null, null, "^[A-Za-z0-9]{1,3}$", "Sezione: fino a 3 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("sezione_comune", Kind.STRING, "false", null, null, "^[A-Za-z0-9]{1,10}$", "Sezione del comune: fino a 10 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("with_owners", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("owners_max_units", Kind.INTEGER, "false", null, null, null, null, null, null, 1, 200, null, null)
    );

    private Catasto(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code foglio}, {@code particella}, {@code searchCatastoType}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static Catasto fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.CATASTO;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Comune: nome, codice ISTAT o codice catastale (es. H501) */
    public String comune() {
        return (String) value("comune");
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

    /** Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) */
    public String provincia() {
        return (String) value("provincia");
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

    /** Cerca anche i proprietari di ogni unita' trovata (a pagamento, per unita') */
    public Boolean withOwners() {
        return (Boolean) value("with_owners");
    }

    /** Numero massimo di unita' di cui cercare i proprietari: oltre, non parte nulla (TOO_MANY_UNITS) */
    public Integer ownersMaxUnits() {
        return (Integer) value("owners_max_units");
    }

    /** Builder di {@link Catasto}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, Catasto> {
        private Builder() {
        }

        /** Comune: nome, codice ISTAT o codice catastale (es. H501) */
        public Builder comune(String comune) {
            return set("comune", comune);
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

        /** Sigla della provincia (es. RM). TN e BZ non sono coperte (catasto tavolare) */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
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

        /** Cerca anche i proprietari di ogni unita' trovata (a pagamento, per unita') */
        public Builder withOwners(Boolean withOwners) {
            return set("with_owners", withOwners);
        }

        /** Numero massimo di unita' di cui cercare i proprietari: oltre, non parte nulla (TOO_MANY_UNITS) */
        public Builder ownersMaxUnits(Integer ownersMaxUnits) {
            return set("owners_max_units", ownersMaxUnits);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected Catasto create() {
            return new Catasto(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.CATASTO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
