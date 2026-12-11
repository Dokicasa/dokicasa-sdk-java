// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.SubjectCatastoType;
import java.util.List;

/**
 * Immobili di una persona da nome e cognome (passo 1: scelta dell'omonimo).
 *
 * <p>POST /api/scanner/immobili-by-name
 *
 * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa
 * richiesta con {@code toBuilder().selectedValue(...)} e il valore scelto.
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(ImmobiliByName.builder().firstName("Mario").lastName("Rossi").build());
 * }</pre>
 */
public final class ImmobiliByName extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("first_name", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("last_name", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("selected_value", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "false", SubjectCatastoType.class, null, null, null, null, null, null, null, null, null)
    );

    private ImmobiliByName(Builder builder) {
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
    public static ImmobiliByName fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.IMMOBILI_BY_NAME;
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

    /** Passo 2: il value dell'omonimo scelto */
    public String selectedValue() {
        return (String) value("selected_value");
    }

    /** Fabbricati, terreni o entrambi */
    public SubjectCatastoType searchCatastoType() {
        return (SubjectCatastoType) value("search_catasto_type");
    }

    /** Builder di {@link ImmobiliByName}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, ImmobiliByName> {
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

        /** Passo 2: il value dell'omonimo scelto */
        public Builder selectedValue(String selectedValue) {
            return set("selected_value", selectedValue);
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
        protected ImmobiliByName create() {
            return new ImmobiliByName(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.IMMOBILI_BY_NAME;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
