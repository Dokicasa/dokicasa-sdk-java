// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.SubjectCatastoType;
import it.dokicasa.sdk.scanner.enums.TipoVisura;
import java.util.List;

/**
 * Visura catastale per soggetto (codice fiscale o partita IVA) in PDF.
 *
 * <p>POST /api/scanner/visura-tax-data
 *
 * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa
 * richiesta con {@code toBuilder().selectedValue(...)} e il valore scelto.
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(VisuraTaxData.builder().provincia("RM").tipoVisura(TipoVisura.ANALITICA).build());
 * }</pre>
 */
public final class VisuraTaxData extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("tipo_visura", Kind.ENUM, "true", TipoVisura.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("tax_code", Kind.STRING, "without:selected_value", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("selected_value", Kind.STRING, "false", null, null, "^[0-9]+#", "Valore di una riga di search-fiscal-code / search-company (campo value)", null, 255, null, null, null, null),
            ParamDef.of("comune", Kind.STRING, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("storica", Kind.BOOLEAN, "false", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("situazione_al", Kind.STRING, "false", null, null, "^[0-9]{4}-[0-9]{2}-[0-9]{2}$", "Data AAAA-MM-GG", null, null, null, null, null, null),
            ParamDef.of("search_catasto_type", Kind.ENUM, "false", SubjectCatastoType.class, null, null, null, null, null, null, null, null, null)
    );

    private VisuraTaxData(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code provincia}, {@code tipoVisura}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static VisuraTaxData fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.VISURA_TAX_DATA;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Sigla della provincia */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Tipo di visura */
    public TipoVisura tipoVisura() {
        return (TipoVisura) value("tipo_visura");
    }

    /** Codice fiscale o partita IVA */
    public String taxCode() {
        return (String) value("tax_code");
    }

    /** In alternativa al codice fiscale: il value di una riga di search-fiscal-code o search-company */
    public String selectedValue() {
        return (String) value("selected_value");
    }

    /** Comune */
    public String comune() {
        return (String) value("comune");
    }

    /** Visura storica (non con COMPLETA) */
    public Boolean storica() {
        return (Boolean) value("storica");
    }

    /** Situazione a una data (AAAA-MM-GG, dal 1900 a oggi) */
    public String situazioneAl() {
        return (String) value("situazione_al");
    }

    /** Fabbricati, terreni o entrambi */
    public SubjectCatastoType searchCatastoType() {
        return (SubjectCatastoType) value("search_catasto_type");
    }

    /** Builder di {@link VisuraTaxData}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, VisuraTaxData> {
        private Builder() {
        }

        /** Sigla della provincia */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Tipo di visura */
        public Builder tipoVisura(TipoVisura tipoVisura) {
            return set("tipo_visura", tipoVisura);
        }

        /** Tipo di visura, come stringa ("ANALITICA" o minuscolo). */
        public Builder tipoVisura(String tipoVisura) {
            return setEnum("tipo_visura", TipoVisura.class, tipoVisura);
        }

        /** Codice fiscale o partita IVA */
        public Builder taxCode(String taxCode) {
            return set("tax_code", taxCode);
        }

        /** In alternativa al codice fiscale: il value di una riga di search-fiscal-code o search-company */
        public Builder selectedValue(String selectedValue) {
            return set("selected_value", selectedValue);
        }

        /** Comune */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Visura storica (non con COMPLETA) */
        public Builder storica(Boolean storica) {
            return set("storica", storica);
        }

        /** Situazione a una data (AAAA-MM-GG, dal 1900 a oggi) */
        public Builder situazioneAl(String situazioneAl) {
            return set("situazione_al", situazioneAl);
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
        protected VisuraTaxData create() {
            return new VisuraTaxData(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.VISURA_TAX_DATA;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
