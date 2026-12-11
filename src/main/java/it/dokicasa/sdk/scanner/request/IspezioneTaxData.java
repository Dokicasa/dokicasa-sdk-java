// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import java.util.List;

/**
 * Ispezione ipotecaria su un soggetto.
 *
 * <p>POST /api/scanner/ispezione-tax-data
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(IspezioneTaxData.builder().taxCode("RSSMRA80A01H501U").comune("Roma").provincia("RM").build());
 * }</pre>
 */
public final class IspezioneTaxData extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("tax_code", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("comune", Kind.STRING, "sdk", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "sdk", null, null, null, null, null, 2, null, null, null, null)
    );

    private IspezioneTaxData(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code taxCode}, {@code comune}, {@code provincia}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static IspezioneTaxData fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.ISPEZIONE_TAX_DATA;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Codice fiscale o partita IVA */
    public String taxCode() {
        return (String) value("tax_code");
    }

    /** Comune, per trovare la conservatoria */
    public String comune() {
        return (String) value("comune");
    }

    /** Sigla della provincia, per trovare la conservatoria */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Builder di {@link IspezioneTaxData}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, IspezioneTaxData> {
        private Builder() {
        }

        /** Codice fiscale o partita IVA */
        public Builder taxCode(String taxCode) {
            return set("tax_code", taxCode);
        }

        /** Comune, per trovare la conservatoria */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Sigla della provincia, per trovare la conservatoria */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected IspezioneTaxData create() {
            return new IspezioneTaxData(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.ISPEZIONE_TAX_DATA;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
