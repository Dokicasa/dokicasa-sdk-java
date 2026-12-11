// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).
package it.dokicasa.sdk.scanner.request;

import it.dokicasa.sdk.ScanType;
import it.dokicasa.sdk.scanner.enums.TipoNota;
import java.util.List;
import java.util.Map;

/**
 * Nota di trascrizione o iscrizione su un soggetto.
 *
 * <p>POST /api/scanner/nota-tax-data
 *
 * <pre>{@code
 * ScannerRequest result = dk.scanner().run(NotaTaxData.builder().taxData("RSSMRA80A01H501U").comune("Roma").provincia("RM").numeroRegistroParticolare("1234").annoRegistro("2020").tipoNota(TipoNota.TRASCRIZIONI).build());
 * }</pre>
 */
public final class NotaTaxData extends AbstractScanRequest {
    private static final List<ParamDef> PARAMS = List.of(
            ParamDef.of("tax_data", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("comune", Kind.STRING, "true", null, null, null, null, null, null, null, null, null, null),
            ParamDef.of("provincia", Kind.STRING, "true", null, null, null, null, null, 2, null, null, null, null),
            ParamDef.of("numero_registro_particolare", Kind.STRING, "true", null, null, "^[0-9]+$", "Numero di registro particolare: solo cifre", null, null, null, null, null, null),
            ParamDef.of("anno_registro", Kind.STRING, "true", null, null, "^[0-9]{4}$", "Anno di 4 cifre", null, null, null, null, null, null),
            ParamDef.of("tipo_nota", Kind.ENUM, "true", TipoNota.class, Map.of("PRIVILEGI_AGRARI", "PRIVILEGI AGRARI"), null, null, null, null, null, null, null, null)
    );

    private NotaTaxData(Builder builder) {
        super(builder);
    }

    /** Builder: i parametri obbligatori sono {@code taxData}, {@code comune}, {@code provincia}, {@code numeroRegistroParticolare}, {@code annoRegistro}, {@code tipoNota}. */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).
     *
     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi
     */
    public static NotaTaxData fromParams(java.util.Map<String, ?> params) {
        return builder().fromParams(params).build();
    }

    /** Un builder che parte da questa richiesta, per variarla. */
    public Builder toBuilder() {
        return copyInto(new Builder());
    }

    @Override
    public ScanType type() {
        return ScanType.NOTA_TAX_DATA;
    }

    @Override
    protected List<ParamDef> definition() {
        return PARAMS;
    }

    /** Codice fiscale o partita IVA */
    public String taxData() {
        return (String) value("tax_data");
    }

    /** Comune */
    public String comune() {
        return (String) value("comune");
    }

    /** Sigla della provincia */
    public String provincia() {
        return (String) value("provincia");
    }

    /** Numero di registro particolare */
    public String numeroRegistroParticolare() {
        return (String) value("numero_registro_particolare");
    }

    /** Anno di registro */
    public String annoRegistro() {
        return (String) value("anno_registro");
    }

    /** Tipo di nota */
    public TipoNota tipoNota() {
        return (TipoNota) value("tipo_nota");
    }

    /** Builder di {@link NotaTaxData}: {@link #build()} controlla i parametri. */
    public static final class Builder extends AbstractScanRequest.Builder<Builder, NotaTaxData> {
        private Builder() {
        }

        /** Codice fiscale o partita IVA */
        public Builder taxData(String taxData) {
            return set("tax_data", taxData);
        }

        /** Comune */
        public Builder comune(String comune) {
            return set("comune", comune);
        }

        /** Sigla della provincia */
        public Builder provincia(String provincia) {
            return set("provincia", provincia);
        }

        /** Numero di registro particolare */
        public Builder numeroRegistroParticolare(String numeroRegistroParticolare) {
            return set("numero_registro_particolare", numeroRegistroParticolare);
        }

        /** Anno di registro */
        public Builder annoRegistro(String annoRegistro) {
            return set("anno_registro", annoRegistro);
        }

        /** Tipo di nota */
        public Builder tipoNota(TipoNota tipoNota) {
            return set("tipo_nota", tipoNota);
        }

        /** Tipo di nota, come stringa ("TRASCRIZIONI" o minuscolo). */
        public Builder tipoNota(String tipoNota) {
            return setEnum("tipo_nota", TipoNota.class, tipoNota);
        }

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        protected NotaTaxData create() {
            return new NotaTaxData(this);
        }

        @Override
        protected ScanType scanType() {
            return ScanType.NOTA_TAX_DATA;
        }

        @Override
        protected List<ParamDef> definition() {
            return PARAMS;
        }
    }
}
