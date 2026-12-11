// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.SubjectCatastoType;
import java.util.List;

/**
 * Immobili intestati a un codice fiscale o a una partita IVA.
 *
 * <p>POST /api/scanner/tax-data
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(TaxData.builder().taxCode("RSSMRA80A01H501U").build());
 * }</pre>
 */
public final class TaxData extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("tax_code", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "false", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("comune", Kind.STRING, "false", null, null, null, null, null, 100, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "false", SubjectCatastoType.class, null, null, null, null, null, null, null, null, null)
    );

    private TaxData(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code taxCode}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static TaxData fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.TAX_DATA;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Codice fiscale (16 caratteri) o partita IVA (11 cifre) */
    public String taxCode() {
        return (String) value("tax_code");
    }

    /** Sigla della provincia, per limitare la ricerca */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Comune (con il nome serve anche la provincia) */
    public String comune() {
        return (String) value("comune");
    }

    /** Fabbricati, terreni o entrambi */
    public SubjectCatastoType searchCatastoType() {
        return (SubjectCatastoType) value("search_catasto_type");
    }

    /** Builder di {@link TaxData}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, TaxData> {
        private Builder() {
        }

        /** Codice fiscale (16 caratteri) o partita IVA (11 cifre) */
        public Builder taxCode(String taxCode) {
            return set("tax_code", taxCode);
        }

        /** Sigla della provincia, per limitare la ricerca */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Comune (con il nome serve anche la provincia) */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Fabbricati, terreni o entrambi */
        public Builder searchCatastoType(SubjectCatastoType searchCatastoType) {
            return set("search_catasto_type", searchCatastoType);
        }

        /** Fabbricati, terreni o entrambi, come stringa ("E" o minuscolo). */
        public Builder searchCatastoType(String searchCatastoType) {
            return setEnum("search_catasto_type", SubjectCatastoType.class, searchCatastoType);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected TaxData create() {
            return new TaxData(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.TAX_DATA;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
