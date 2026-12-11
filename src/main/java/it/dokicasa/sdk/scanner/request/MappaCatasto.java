// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.FormatoMappa;
import it.dokicasa.sdk.scanner.enums.MappaTipoRichiesta;
import it.dokicasa.sdk.scanner.enums.TipoFoglio;
import java.util.List;
import java.util.Map;

/**
 * Estratto di mappa catastale in PDF.
 *
 * <p>POST /api/scanner/mappa-catasto
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(MappaCatasto.builder().comune("Roma").provincia("RM").foglio("123").particella("45").tipoRichiesta(MappaTipoRichiesta.ATTUALITA).tipoFoglio(TipoFoglio.INTERO).formato(FormatoMappa.A3).build());
 * }</pre>
 */
public final class MappaCatasto extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("foglio", Kind.STRING, "true", null, null, "^[A-Za-z0-9]{1,4}$", "Foglio: da 1 a 4 caratteri, lettere o cifre", null, null, null, null, null, null),
            ParamDef.of("particella", Kind.STRING, "true", null, null, "^[0-9]{1,5}(/[0-9A-Za-z]{1,4})?$", "Particella: da 1 a 5 cifre, eventualmente /denominatore", null, null, null, null, null, null),
            ParamDef.of("tipo_richiesta", Kind.ENUM, "true", MappaTipoRichiesta.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("tipo_foglio", Kind.ENUM, "true", TipoFoglio.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("formato", Kind.ENUM, "true", FormatoMappa.class, null, null, null, null, null, null, null, null, null),
            ParamDef.of("subalterno", Kind.STRING, "false", null, null, "^(?!0+$)[0-9]{1,4}$", "Subalterno: da 1 a 4 cifre, diverso da 0", null, null, null, null, null, null),
            ParamDef.of("sezione", Kind.STRING, "false", null, null, "^[A-Za-z0-9]{1,3}$", "Sezione: fino a 3 caratteri, lettere o cifre", null, null, null, null, null, null)
    );

    private MappaCatasto(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code comune}, {@code provincia}, {@code foglio}, {@code particella}, {@code tipoRichiesta}, {@code tipoFoglio}, {@code formato}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static MappaCatasto fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.MAPPA_CATASTO;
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

    /** Mappa attuale o storica */
    public MappaTipoRichiesta tipoRichiesta() {
        return (MappaTipoRichiesta) value("tipo_richiesta");
    }

    /** Foglio intero o mappe limitrofe */
    public TipoFoglio tipoFoglio() {
        return (TipoFoglio) value("tipo_foglio");
    }

    /** Formato (A4 non ammesso con il foglio intero) */
    public FormatoMappa formato() {
        return (FormatoMappa) value("formato");
    }

    /** Subalterno */
    public String subalterno() {
        return (String) value("subalterno");
    }

    /** Sezione */
    public String sezione() {
        return (String) value("sezione");
    }

    /** Builder di {@link MappaCatasto}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, MappaCatasto> {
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

        /** Mappa attuale o storica */
        public Builder tipoRichiesta(MappaTipoRichiesta tipoRichiesta) {
            return set("tipo_richiesta", tipoRichiesta);
        }

        /** Mappa attuale o storica, come stringa ("ATTUALITA" o minuscolo). */
        public Builder tipoRichiesta(String tipoRichiesta) {
            return setEnum("tipo_richiesta", MappaTipoRichiesta.class, tipoRichiesta);
        }

        /** Foglio intero o mappe limitrofe */
        public Builder tipoFoglio(TipoFoglio tipoFoglio) {
            return set("tipo_foglio", tipoFoglio);
        }

        /** Foglio intero o mappe limitrofe, come stringa ("INTERO" o minuscolo). */
        public Builder tipoFoglio(String tipoFoglio) {
            return setEnum("tipo_foglio", TipoFoglio.class, tipoFoglio);
        }

        /** Formato (A4 non ammesso con il foglio intero) */
        public Builder formato(FormatoMappa formato) {
            return set("formato", formato);
        }

        /** Formato (A4 non ammesso con il foglio intero), come stringa ("A3" o minuscolo). */
        public Builder formato(String formato) {
            return setEnum("formato", FormatoMappa.class, formato);
        }

        /** Subalterno */
        public Builder subalterno(String subalterno) {
            return set("subalterno", subalterno);
        }

        /** Sezione */
        public Builder sezione(String sezione) {
            return set("sezione", sezione);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected MappaCatasto create() {
            return new MappaCatasto(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.MAPPA_CATASTO;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }

        @Override
        protected List<CrossRule> crossRules() {
            return List.of(CrossRule.of(Map.of("tipo_foglio", "INTERO"), Map.of("formato", List.of("A4")), "Il formato A4 non e' consentito con il foglio intero: usare A3 o SCALA_ORIGINARIA"));
        }
    }
}
