// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import java.util.List;

/**
 * Trova un'azienda dalla ragione sociale.
 *
 * <p>POST /api/scanner/search-company
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(SearchCompany.builder().companyName("Dokidoc").build());
 * }</pre>
 */
public final class SearchCompany extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("company_name", Kind.STRING, "true", null, null, null, null, 2, 150, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "false", null, null, null, null, null, 2, null, null, null, null)
    );

    private SearchCompany(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code companyName}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static SearchCompany fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.SEARCH_COMPANY;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Ragione sociale */
    public String companyName() {
        return (String) value("company_name");
    }

    /** Sigla della provincia */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Builder di {@link SearchCompany}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, SearchCompany> {
        private Builder() {
        }

        /** Ragione sociale */
        public Builder companyName(String companyName) {
            return set("company_name", companyName);
        }

        /** Sigla della provincia */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected SearchCompany create() {
            return new SearchCompany(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.SEARCH_COMPANY;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
