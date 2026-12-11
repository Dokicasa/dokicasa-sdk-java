package it.dokicasa.sdk.codegen;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Genera dalla specifica ({@code spec/scanner.json}, copia di {@code sdk/spec/scanner.resolved.json}
 * di dokicasa-api) le classi tipizzate del Market Scanner:
 *
 * <ul>
 *   <li>{@code scanner/enums}: valori ammessi (TipoVisura, CatastoType, ...)</li>
 *   <li>{@code scanner/request}: una classe con builder per tipo di ricerca</li>
 *   <li>{@code scanner/model}: accessori dei modelli delle risposte</li>
 *   <li>{@code docs/ricerche.md}: riferimento di tutti i tipi con i parametri</li>
 * </ul>
 *
 * <p>Si lancia con {@code tools/generate.sh} (riscrive i file); il test GeneratedCodeTest controlla
 * che siano aggiornati. La logica (validazione,
 * conversioni, metodi comodi) sta nelle classi scritte a mano: AbstractScanRequest,
 * AbstractModel, ScannerRequest, Unit.
 */
public final class Generator {
    static final String MARK = "// GENERATO da spec/scanner.json: non modificare a mano (vedi Generator nei test).";
    private static final String BASE = "src/main/java/it/dokicasa/sdk/scanner/";

    /** Enum gia' esistenti nell'SDK (API pubblica dalla 0.1): si riusano. */
    private static final Map<String, String> EXISTING_ENUMS = Map.of(
            "ScanStatus", "it.dokicasa.sdk.ScannerRequestStatus",
            "OwnersLookupStatus", "it.dokicasa.sdk.OwnersLookupStatus");
    /** Modelli con comportamento scritto a mano: si genera la base XxxFields. */
    private static final Set<String> HANDWRITTEN = Set.of("ScannerRequest", "Unit");
    /** Modelli gia' esistenti fuori dal package. */
    private static final Map<String, String> EXISTING_MODELS = Map.of("OwnersLookup", "it.dokicasa.sdk.OwnersLookup");
    private static final Map<String, String> EXAMPLES = new LinkedHashMap<>();

    static {
        EXAMPLES.put("comune", "\"Roma\"");
        EXAMPLES.put("provincia", "\"RM\"");
        EXAMPLES.put("foglio", "\"123\"");
        EXAMPLES.put("particella", "\"45\"");
        EXAMPLES.put("tax_code", "\"RSSMRA80A01H501U\"");
        EXAMPLES.put("tax_data", "\"RSSMRA80A01H501U\"");
        EXAMPLES.put("first_name", "\"Mario\"");
        EXAMPLES.put("last_name", "\"Rossi\"");
        EXAMPLES.put("company_name", "\"Dokidoc\"");
        EXAMPLES.put("indirizzo", "\"Via del Corso\"");
        EXAMPLES.put("numero_registro_particolare", "\"1234\"");
        EXAMPLES.put("anno_registro", "\"2020\"");
        EXAMPLES.put("month", "7");
        EXAMPLES.put("year", "2026");
    }

    private final JsonNode spec;
    private final Map<String, String> files = new LinkedHashMap<>();

    private Generator(JsonNode spec) {
        this.spec = spec;
    }

    /**
     * Da riga di comando ({@code tools/generate.sh}): scrive i file, o con {@code --check} esce con 1 se
     * non sono aggiornati. Non serve compilare l'SDK: e' lanciabile come file sorgente singolo.
     */
    public static void main(String[] args) throws IOException {
        Path root = Path.of("").toAbsolutePath();
        if (args.length > 0 && args[0].equals("--check")) {
            List<String> stale = stale(root);
            if (!stale.isEmpty()) {
                System.err.println("File generati non aggiornati (tools/generate.sh):\n- " + String.join("\n- ", stale));
                System.exit(1);
            }
            System.out.println("Classi generate aggiornate.");
            return;
        }
        System.out.println("Generati " + write(root) + " file da spec/scanner.json");
    }

    /** I file da generare: percorso relativo alla root del progetto -> contenuto. */
    public static Map<String, String> generate(Path root) throws IOException {
        Generator g = new Generator(new ObjectMapper().readTree(root.resolve("spec/scanner.json").toFile()));
        g.enums();
        g.requests();
        g.models();
        g.docs();
        return g.files;
    }

    /** I file generati che non corrispondono (mancanti, diversi o non piu' nella specifica). */
    public static List<String> stale(Path root) throws IOException {
        Map<String, String> expected = generate(root);
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, String> e : expected.entrySet()) {
            Path file = root.resolve(e.getKey());
            if (!Files.exists(file) || !Files.readString(file, StandardCharsets.UTF_8).equals(e.getValue())) {
                out.add(e.getKey());
            }
        }
        for (Path existing : generatedFiles(root)) {
            String rel = root.relativize(existing).toString().replace('\\', '/');
            if (!expected.containsKey(rel)) {
                out.add(rel + " (non piu' nella specifica)");
            }
        }
        return out;
    }

    /** Scrive i file generati e cancella quelli che la specifica non ha piu'. */
    public static int write(Path root) throws IOException {
        Map<String, String> expected = generate(root);
        for (Path existing : generatedFiles(root)) {
            if (!expected.containsKey(root.relativize(existing).toString().replace('\\', '/'))) {
                Files.delete(existing);
            }
        }
        for (Map.Entry<String, String> e : expected.entrySet()) {
            Path file = root.resolve(e.getKey());
            Files.createDirectories(file.getParent());
            Files.writeString(file, e.getValue(), StandardCharsets.UTF_8);
        }
        return expected.size();
    }

    private static List<Path> generatedFiles(Path root) throws IOException {
        List<Path> out = new ArrayList<>();
        for (String dir : List.of("enums", "request", "model")) {
            Path path = root.resolve(BASE + dir);
            if (!Files.isDirectory(path)) {
                continue;
            }
            try (Stream<Path> stream = Files.list(path)) {
                for (Path file : stream.collect(Collectors.toList())) {
                    if (Files.readString(file, StandardCharsets.UTF_8).contains(MARK)) {
                        out.add(file);
                    }
                }
            }
        }
        return out;
    }

    // ---------------------------------------------------------------- nomi

    static String camel(String name) {
        StringBuilder out = new StringBuilder();
        boolean upper = false;
        for (char c : name.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c == '_' || c == '-' || c == ' ') {
                upper = true;
            } else {
                out.append(upper ? Character.toUpperCase(c) : c);
                upper = false;
            }
        }
        return out.toString();
    }

    static String constant(String value, String label) {
        String base = value.length() == 1 ? label : value;
        String ascii = java.text.Normalizer.normalize(base, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return ascii.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "").toUpperCase(Locale.ROOT);
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static String doc(String s) {
        return s.replace("*/", "* /").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private String enumClass(String name) {
        return EXISTING_ENUMS.containsKey(name) ? EXISTING_ENUMS.get(name) : "it.dokicasa.sdk.scanner.enums." + name;
    }

    private static String header(String pkg) {
        return MARK + "\npackage " + pkg + ";\n\n";
    }

    // ---------------------------------------------------------------- enum

    private void enums() {
        Iterator<Map.Entry<String, JsonNode>> it = spec.get("enums").properties().iterator();
        while (it.hasNext()) {
            Map.Entry<String, JsonNode> e = it.next();
            String name = e.getKey();
            if (EXISTING_ENUMS.containsKey(name)) {
                continue;
            }
            StringBuilder cases = new StringBuilder();
            Iterator<Map.Entry<String, JsonNode>> values = e.getValue().get("values").properties().iterator();
            while (values.hasNext()) {
                Map.Entry<String, JsonNode> v = values.next();
                String label = v.getValue().asText();
                cases.append("    /** ").append(doc(label)).append(" */\n    ")
                        .append(constant(v.getKey(), label)).append("(").append(quote(v.getKey())).append(", ").append(quote(label)).append(")")
                        .append(values.hasNext() ? ",\n" : ";\n");
            }
            files.put(BASE + "enums/" + name + ".java", header("it.dokicasa.sdk.scanner.enums")
                    + "import com.fasterxml.jackson.annotation.JsonValue;\nimport it.dokicasa.sdk.ApiValue;\n\n"
                    + "/** " + doc(e.getValue().get("description").asText()) + ". */\n"
                    + "public enum " + name + " implements ApiValue {\n" + cases + "\n"
                    + "    private final String value;\n    private final String label;\n\n"
                    + "    " + name + "(String value, String label) {\n        this.value = value;\n        this.label = label;\n    }\n\n"
                    + "    /** Il valore dell'API. */\n    @Override\n    @JsonValue\n    public String value() {\n        return value;\n    }\n\n"
                    + "    /** Etichetta leggibile, in italiano. */\n    public String label() {\n        return label;\n    }\n\n"
                    + "    /** Dal valore dell'API (maiuscole o minuscole), o null se sconosciuto. */\n"
                    + "    public static " + name + " tryFrom(String value) {\n        for (" + name + " c : values()) {\n"
                    + "            if (c.value.equalsIgnoreCase(value)) {\n                return c;\n            }\n        }\n        return null;\n    }\n}\n");
        }
    }

    // ---------------------------------------------------------------- richieste

    private void requests() {
        Iterator<Map.Entry<String, JsonNode>> it = spec.get("types").properties().iterator();
        while (it.hasNext()) {
            Map.Entry<String, JsonNode> e = it.next();
            String slug = e.getKey();
            JsonNode type = e.getValue();
            String cls = type.get("class").asText();
            List<JsonNode> params = new ArrayList<>();
            List<JsonNode> optional = new ArrayList<>();
            for (JsonNode p : type.get("params")) {
                if (p.path("common").asBoolean(false)) {
                    continue;
                }
                String req = p.get("required").asText();
                if (req.equals("true") || req.equals("sdk")) {
                    params.add(p);
                } else {
                    optional.add(p);
                }
            }
            List<JsonNode> required = new ArrayList<>(params);
            params.addAll(optional);

            Set<String> imports = new TreeSet<>(List.of("it.dokicasa.sdk.ScanType", "java.util.List"));
            List<String> omitted = new ArrayList<>();
            type.path("omit_common").forEach(o -> omitted.add(o.asText()));
            StringBuilder defs = new StringBuilder();
            StringBuilder accessors = new StringBuilder();
            StringBuilder setters = new StringBuilder();
            List<String> example = new ArrayList<>();
            boolean needsMap = false;
            for (JsonNode p : params) {
                String name = p.get("name").asText();
                String prop = camel(name);
                String desc = doc(p.path("description").asText(name));
                String kind = p.get("type").asText();
                String javaType = paramJavaType(p);
                String enumType = null;
                if (kind.equals("enum")) {
                    enumType = p.get("enum").asText();
                    imports.add(enumClass(enumType));
                } else if (kind.equals("number")) {
                    imports.add("java.math.BigDecimal");
                }
                String wire = "null";
                if (p.has("wire")) {
                    needsMap = true;
                    List<String> pairs = new ArrayList<>();
                    p.get("wire").properties().forEach(w -> pairs.add(quote(w.getKey()) + ", " + quote(w.getValue().asText())));
                    wire = "Map.of(" + String.join(", ", pairs) + ")";
                }
                String hint = p.has("pattern") ? quote(spec.get("patterns").get(p.get("pattern").asText()).get("description").asText()) : "null";
                defs.append("            ParamDef.of(").append(quote(name)).append(", Kind.").append(kind.equals("enum") ? "ENUM" : kind.toUpperCase(Locale.ROOT))
                        .append(", ").append(quote(p.get("required").asText())).append(", ").append(enumType == null ? "null" : enumType + ".class")
                        .append(", ").append(wire).append(", ").append(p.has("regex") ? quote(p.get("regex").asText()) : "null").append(", ").append(hint)
                        .append(", ").append(intOrNull(p, "minLength")).append(", ").append(intOrNull(p, "maxLength"))
                        .append(", ").append(numberOrNull(p, "min")).append(", ").append(numberOrNull(p, "max"))
                        .append(", ").append(p.has("items") ? "Kind." + p.get("items").asText().toUpperCase(Locale.ROOT) : "null")
                        .append(", ").append(intOrNull(p, "maxItems")).append("),\n");

                accessors.append("    /** ").append(desc).append(" */\n").append(kind.equals("list") ? "    @SuppressWarnings(\"unchecked\")\n" : "")
                        .append("    public ").append(javaType).append(" ").append(prop)
                        .append("() {\n        return (").append(javaType).append(") value(").append(quote(name)).append(");\n    }\n\n");

                setters.append("        /** ").append(desc).append(" */\n        public Builder ").append(prop).append("(").append(javaType).append(" ").append(prop)
                        .append(") {\n            return set(").append(quote(name)).append(", ").append(prop).append(");\n        }\n\n");
                if (kind.equals("number")) {
                    setters.append("        /** ").append(desc).append(" */\n        public Builder ").append(prop).append("(double ").append(prop)
                            .append(") {\n            return set(").append(quote(name)).append(", BigDecimal.valueOf(").append(prop).append("));\n        }\n\n");
                }
                if (kind.equals("list")) {
                    String item = listItemType(p);
                    setters.append("        /** ").append(desc).append(" */\n        public Builder ").append(prop).append("(").append(item).append("... ").append(prop)
                            .append(") {\n            return set(").append(quote(name)).append(", ").append(prop).append(" == null ? null : java.util.Arrays.asList(").append(prop).append("));\n        }\n\n");
                }
                if (enumType != null) {
                    setters.append("        /** ").append(desc).append(", come stringa (\"").append(firstEnumValue(enumType)).append("\" o minuscolo). */\n        public Builder ")
                            .append(prop).append("(String ").append(prop).append(") {\n            return setEnum(").append(quote(name)).append(", ").append(enumType)
                            .append(".class, ").append(prop).append(");\n        }\n\n");
                }
                if (required.contains(p)) {
                    String value = enumType != null ? enumType + "." + firstEnumConstant(enumType)
                            : EXAMPLES.getOrDefault(name, kind.equals("integer") || kind.equals("number") ? "1" : "\"...\"");
                    example.add("." + prop + "(" + value + ")");
                }
            }
            if (needsMap) {
                imports.add("java.util.Map");
            }
            String cross = "";
            if (!omitted.isEmpty()) {
                imports.add("java.util.Set");
                cross += "        @Override\n        protected Set<String> omittedCommon() {\n            return Set.of(" + omitted.stream().map(Generator::quote).collect(Collectors.joining(", ")) + ");\n        }\n\n";
            }
            if (type.has("rules")) {
                imports.add("java.util.Map");
                List<String> rules = new ArrayList<>();
                for (JsonNode rule : type.get("rules")) {
                    List<String> when = new ArrayList<>();
                    rule.get("when").properties().forEach(w -> when.add(quote(w.getKey()) + ", " + quote(w.getValue().asText())));
                    List<String> forbid = new ArrayList<>();
                    rule.get("forbid").properties().forEach(f -> {
                        List<String> vals = new ArrayList<>();
                        f.getValue().forEach(v -> vals.add(quote(v.asText())));
                        forbid.add(quote(f.getKey()) + ", List.of(" + String.join(", ", vals) + ")");
                    });
                    rules.add("CrossRule.of(Map.of(" + String.join(", ", when) + "), Map.of(" + String.join(", ", forbid) + "), " + quote(rule.get("message").asText()) + ")");
                }
                cross += "        @Override\n        protected List<CrossRule> crossRules() {\n            return List.of(" + String.join(", ", rules) + ");\n        }\n\n";
            }
            List<String> stepParams = new ArrayList<>();
            for (String step : List.of("selected_value", "address_value", "elaborato_planimetrico")) {
                if (params.stream().anyMatch(p -> p.get("name").asText().equals(step))) {
                    stepParams.add(camel(step) + "(...)");
                }
            }
            String multi = stepParams.isEmpty() ? "" : " *\n * <p>Ricerca in piu' passi: il primo risultato propone delle scelte; si rilancia la stessa\n * richiesta con {@code toBuilder()." + String.join("} / {@code ", stepParams) + "} e il valore scelto.\n";
            String importBlock = imports.stream().map(i -> "import " + i + ";").collect(Collectors.joining("\n"));
            String scanConst = slug.toUpperCase(Locale.ROOT).replace('-', '_');

            files.put(BASE + "request/" + cls + ".java", header("it.dokicasa.sdk.scanner.request") + importBlock + "\n\n"
                    + "/**\n * " + doc(type.get("summary").asText()) + ".\n *\n * <p>POST /api/scanner/" + slug + "\n" + multi + " *\n * <pre>{@code\n"
                    + " * ScannerRequest result = dk.scanner().run(" + cls + ".builder()" + String.join("", example) + ".build());\n * }</pre>\n */\n"
                    + "public final class " + cls + " extends AbstractScanRequest {\n"
                    + "    private static final List<ParamDef> PARAMS = List.of(\n" + defs.toString().replaceAll(",\n$", "\n") + "    );\n\n"
                    + "    private " + cls + "(Builder builder) {\n        super(builder);\n    }\n\n"
                    + "    /** Builder: i parametri obbligatori sono " + required.stream().map(p -> "{@code " + camel(p.get("name").asText()) + "}").collect(Collectors.joining(", ")) + ". */\n"
                    + "    public static Builder builder() {\n        return new Builder();\n    }\n\n"
                    + "    /**\n     * Dalla mappa con le chiavi dell'API (lo stile di {@code Params.of(...)}).\n     *\n     * @throws it.dokicasa.sdk.exception.InvalidRequestException se i parametri non sono validi\n     */\n"
                    + "    public static " + cls + " fromParams(java.util.Map<String, ?> params) {\n        return builder().fromParams(params).build();\n    }\n\n"
                    + "    /** Un builder che parte da questa richiesta, per variarla. */\n    public Builder toBuilder() {\n        return copyInto(new Builder());\n    }\n\n"
                    + "    @Override\n    public ScanType type() {\n        return ScanType." + scanConst + ";\n    }\n\n"
                    + "    @Override\n    protected List<ParamDef> definition() {\n        return PARAMS;\n    }\n\n"
                    + accessors
                    + "    /** Builder di {@link " + cls + "}: {@link #build()} controlla i parametri. */\n"
                    + "    public static final class Builder extends AbstractScanRequest.Builder<Builder, " + cls + "> {\n"
                    + "        private Builder() {\n        }\n\n"
                    + setters
                    + "        @Override\n        protected Builder self() {\n            return this;\n        }\n\n"
                    + "        @Override\n        protected " + cls + " create() {\n            return new " + cls + "(this);\n        }\n\n"
                    + "        @Override\n        protected ScanType scanType() {\n            return ScanType." + scanConst + ";\n        }\n\n"
                    + "        @Override\n        protected List<ParamDef> definition() {\n            return PARAMS;\n        }\n"
                    + (cross.isEmpty() ? "" : "\n" + cross.replaceAll("\n\n$", "\n"))
                    + "    }\n}\n");
        }
    }

    private static String intOrNull(JsonNode p, String key) {
        return p.has(key) ? String.valueOf(p.get(key).asInt()) : "null";
    }

    /** min/max: intero com'e' (1), decimale come letterale double (0.5). */
    private static String numberOrNull(JsonNode p, String key) {
        if (!p.has(key)) {
            return "null";
        }
        JsonNode n = p.get(key);
        return n.isIntegralNumber() ? String.valueOf(n.asLong()) : n.asText();
    }

    /** Tipo Java di un parametro di richiesta. */
    private static String paramJavaType(JsonNode p) {
        switch (p.get("type").asText()) {
            case "enum":
                return p.get("enum").asText();
            case "integer":
                return "Integer";
            case "number":
                return "BigDecimal";
            case "boolean":
                return "Boolean";
            case "list":
                return "List<" + listItemType(p) + ">";
            default:
                return "String";
        }
    }

    /** Tipo degli elementi di un parametro list (items: string o integer). */
    private static String listItemType(JsonNode p) {
        return p.path("items").asText("string").equals("integer") ? "Integer" : "String";
    }

    private String firstEnumValue(String enumName) {
        return spec.get("enums").get(enumName).get("values").fieldNames().next();
    }

    private String firstEnumConstant(String enumName) {
        Map.Entry<String, JsonNode> first = spec.get("enums").get(enumName).get("values").properties().iterator().next();
        return constant(first.getKey(), first.getValue().asText());
    }

    // ---------------------------------------------------------------- modelli

    private void models() {
        Iterator<Map.Entry<String, JsonNode>> it = spec.get("models").properties().iterator();
        while (it.hasNext()) {
            Map.Entry<String, JsonNode> e = it.next();
            String name = e.getKey();
            if (EXISTING_MODELS.containsKey(name)) {
                continue;
            }
            boolean handwritten = HANDWRITTEN.contains(name);
            String cls = handwritten ? name + "Fields" : name;
            Set<String> imports = new TreeSet<>(List.of("com.fasterxml.jackson.databind.JsonNode"));
            StringBuilder accessors = new StringBuilder();
            Iterator<Map.Entry<String, JsonNode>> fields = e.getValue().get("fields").properties().iterator();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> f = fields.next();
                JsonNode def = f.getValue();
                String accessor = camel(def.path("sdk_name").asText(f.getKey()));
                List<String> sources = new ArrayList<>();
                if (def.has("source")) {
                    def.get("source").forEach(s -> sources.add(quote(s.asText())));
                } else {
                    sources.add(quote(f.getKey()));
                }
                String paths = String.join(", ", sources);
                String desc = doc(def.path("description").asText(f.getKey().replace('_', ' ')));
                String returnType;
                String body;
                switch (def.get("type").asText()) {
                    case "integer":
                        if (def.has("default")) {
                            returnType = "long";
                            body = "integerOr(" + def.get("default").asLong() + "L, " + paths + ")";
                        } else {
                            returnType = "Long";
                            body = "integer(" + paths + ")";
                        }
                        break;
                    case "number":
                    case "decimal":
                        imports.add("java.math.BigDecimal");
                        returnType = "BigDecimal";
                        body = "decimal(" + paths + ")";
                        break;
                    case "boolean":
                        if (def.has("default")) {
                            returnType = "boolean";
                            body = "Boolean.TRUE.equals(bool(" + paths + "))" + (def.get("default").asBoolean() ? " || bool(" + paths + ") == null" : "");
                        } else {
                            returnType = "Boolean";
                            body = "bool(" + paths + ")";
                        }
                        break;
                    case "datetime":
                        imports.add("java.time.OffsetDateTime");
                        returnType = "OffsetDateTime";
                        body = "dateTime(" + paths + ")";
                        break;
                    case "enum":
                        String enumType = enumClass(def.get("enum").asText());
                        imports.add(enumType);
                        returnType = enumType.substring(enumType.lastIndexOf('.') + 1);
                        body = "enumValue(" + returnType + ".class, " + paths + ")";
                        break;
                    case "map":
                        imports.add("java.util.Map");
                        if (def.has("model")) {
                            returnType = "Map<String, " + def.get("model").asText() + ">";
                            body = "mapOf(" + def.get("model").asText() + "::of, " + paths + ")";
                        } else {
                            returnType = "Map<String, String>";
                            body = "stringMap(" + paths + ")";
                        }
                        break;
                    case "raw":
                        returnType = "JsonNode";
                        body = "first(" + paths + ")";
                        break;
                    case "model":
                        String model = def.get("model").asText();
                        if (EXISTING_MODELS.containsKey(model)) {
                            imports.add(EXISTING_MODELS.get(model));
                            returnType = model;
                            body = model + ".from(raw()).orElse(null)";
                        } else {
                            returnType = model;
                            body = "model(" + model + "::of, " + paths + ")";
                        }
                        break;
                    case "list":
                        imports.add("java.util.List");
                        if (def.has("model")) {
                            returnType = "List<" + def.get("model").asText() + ">";
                            body = "listOf(" + def.get("model").asText() + "::of, " + paths + ")";
                        } else if (def.path("items").asText("string").equals("integer")) {
                            returnType = "List<Long>";
                            body = "longList(" + paths + ")";
                        } else {
                            returnType = "List<String>";
                            body = "stringList(" + paths + ")";
                        }
                        break;
                    default:
                        returnType = "String";
                        body = (def.path("exact").asBoolean(false) ? "exactStr(" : "str(") + paths + ")";
                }
                accessors.append("    /** ").append(desc).append(" */\n    public ").append(returnType).append(" ").append(accessor)
                        .append("() {\n        return ").append(body).append(";\n    }\n\n");
            }
            String importBlock = imports.stream().map(i -> "import " + i + ";").collect(Collectors.joining("\n"));
            String body = accessors.toString().replaceAll("\n\n$", "\n");
            String description = doc(e.getValue().get("description").asText());
            String content = handwritten
                    ? header("it.dokicasa.sdk.scanner.model") + importBlock + "\n\n/**\n * Accessori di {@link " + name + "}: " + description
                    + ".\n * Generata dalla specifica; i metodi comodi stanno in {@link " + name + "}.\n */\n"
                    + "public abstract class " + cls + " extends AbstractModel {\n    " + cls + "(JsonNode raw) {\n        super(raw);\n    }\n\n" + body + "}\n"
                    : header("it.dokicasa.sdk.scanner.model") + importBlock + "\n\n/**\n * " + description
                    + ".\n *\n * <p>Ogni campo ha il suo accessore; {@link #raw()} e {@link #get(String)} danno il JSON dell'API cosi' com'e'.\n */\n"
                    + "public final class " + cls + " extends AbstractModel {\n    private " + cls + "(JsonNode raw) {\n        super(raw);\n    }\n\n"
                    + "    /** Dal JSON dell'API. */\n    public static " + cls + " of(JsonNode raw) {\n        return new " + cls + "(raw);\n    }\n\n" + body + "}\n";
            files.put(BASE + "model/" + cls + ".java", content);
        }
    }

    // ---------------------------------------------------------------- docs/ricerche.md

    private static String omittedText(JsonNode type) {
        List<String> out = new ArrayList<>();
        type.get("omit_common").forEach(o -> out.add("`" + camel(o.asText()) + "()`"));
        return String.join(", ", out);
    }

    private void docs() {
        StringBuilder md = new StringBuilder("# Tipi di ricerca\n\n<!-- GENERATO da spec/scanner.json: non modificare a mano. -->\n\n")
                .append("Una classe per ogni tipo, in `it.dokicasa.sdk.scanner.request`, con il suo builder: i parametri\n")
                .append("obbligatori sono controllati da `build()`, che lancia `InvalidRequestException` prima di qualsiasi\n")
                .append("chiamata. Tutti i builder hanno in piu' `webhook()`, `callback()`, `forceRefresh()` ed `extra()`\n")
                .append("(salvo dove indicato). Tra parentesi i valori minimo e massimo.\n\n")
                .append("Specifica: versione ").append(spec.get("version").asText()).append(".\n\n| Classe | Tipo API | Cosa fa |\n|---|---|---|\n");
        spec.get("types").properties().forEach(e -> md.append("| [`").append(e.getValue().get("class").asText()).append("`](#")
                .append(e.getValue().get("class").asText().toLowerCase(Locale.ROOT)).append(") | `").append(e.getKey()).append("` | ")
                .append(e.getValue().get("summary").asText()).append(" |\n"));
        spec.get("types").properties().forEach(e -> {
            JsonNode type = e.getValue();
            md.append("\n## ").append(type.get("class").asText()).append("\n\n").append(type.get("summary").asText()).append(". `POST /api/scanner/")
                    .append(e.getKey()).append("`, risultato: `").append(type.get("result").asText()).append("`.\n\n")
                    .append(type.has("omit_common") ? "Senza " + omittedText(type) + ": questa ricerca non li accetta.\n\n" : "")
                    .append("| Metodo del builder | Parametro API | Tipo | Obbligatorio | Descrizione |\n|---|---|---|---|---|\n");
            for (JsonNode p : type.get("params")) {
                if (p.path("common").asBoolean(false)) {
                    continue;
                }
                String req = p.get("required").asText();
                String reqText = req.equals("true") || req.equals("sdk") ? "si" : req.startsWith("without:") ? "se manca `" + req.substring(8) + "`"
                        : req.startsWith("with:") ? "con `" + req.substring(5) + "`" : "";
                String t = p.get("type").asText();
                String javaType = paramJavaType(p).replace("<", "&lt;").replace(">", "&gt;");
                if (p.has("min") || p.has("max")) {
                    javaType += !p.has("max") ? " (da " + p.get("min").asText() + ")" : !p.has("min") ? " (fino a " + p.get("max").asText() + ")"
                            : " (" + p.get("min").asText() + "-" + p.get("max").asText() + ")";
                }
                if (p.has("maxItems")) {
                    javaType += ", al massimo " + p.get("maxItems").asInt();
                }
                md.append("| `").append(camel(p.get("name").asText())).append("()` | `").append(p.get("name").asText()).append("` | ").append(javaType)
                        .append(" | ").append(reqText).append(" | ").append(p.path("description").asText()).append(" |\n");
            }
        });
        md.append("\n## Valori ammessi\n");
        spec.get("enums").properties().forEach(e -> {
            md.append("\n### ").append(e.getKey()).append("\n\n").append(e.getValue().get("description").asText()).append(". `")
                    .append(enumClass(e.getKey())).append("`\n\n| Costante | Valore | Significato |\n|---|---|---|\n");
            e.getValue().get("values").properties().forEach(v -> md.append("| `").append(constant(v.getKey(), v.getValue().asText()))
                    .append("` | `").append(v.getKey()).append("` | ").append(v.getValue().asText()).append(" |\n"));
        });
        files.put("docs/ricerche.md", md.toString());
    }
}
