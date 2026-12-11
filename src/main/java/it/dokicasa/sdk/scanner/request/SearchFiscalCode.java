// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import java.util.List;

/**
 * Trova il codice fiscale di una persona da nome e cognome.
 *
 * <p>POST /api/scanner/search-fiscal-code
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(SearchFiscalCode.builder().firstName("Mario").lastName("Rossi").build());
 * }</pre>
 */
public final class SearchFiscalCode extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("first_name", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("last_name", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "false", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("birth_date", Kind.STRING, "false", null, null, "^[0-9]{4}-[0-9]{2}-[0-9]{2}$", "Data AAAA-MM-GG", null, null, null, null, null, null)
    );

    private SearchFiscalCode(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code firstName}, {@code lastName}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static SearchFiscalCode fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.SEARCH_FISCAL_CODE;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Nome */
    public String firstName() {
        return (String) value("first_name");
    }

    /** Cognome */
    public String lastName() {
        return (String) value("last_name");
    }

    /** Sigla della provincia (senza: tutta Italia) */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Data di nascita (AAAA-MM-GG) */
    public String birthDate() {
        return (String) value("birth_date");
    }

    /** Builder di {@link SearchFiscalCode}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, SearchFiscalCode> {
        private Builder() {
        }

        /** Nome */
        public Builder firstName(String firstName) {
            return set("first_name", firstName);
        }

        /** Cognome */
        public Builder lastName(String lastName) {
            return set("last_name", lastName);
        }

        /** Sigla della provincia (senza: tutta Italia) */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Data di nascita (AAAA-MM-GG) */
        public Builder birthDate(String birthDate) {
            return set("birth_date", birthDate);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected SearchFiscalCode create() {
            return new SearchFiscalCode(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.SEARCH_FISCAL_CODE;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
