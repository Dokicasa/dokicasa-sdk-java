package it.dokicasa.sdk.codegen;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Le classi generate (scanner/enums, scanner/request, scanner/model, docs/ricerche.md) devono
 * corrispondere a spec/scanner.json. Per rigenerarle: {@code tools/generate.sh}.
 */
class GeneratedCodeTest {

    @Test
    void ilCodiceGeneratoEAllineatoAllaSpecifica() throws Exception {
        Path root = Path.of("").toAbsolutePath();
        List<String> stale = Generator.stale(root);
        assertEquals(List.of(), stale, "File generati non aggiornati: lanciare tools/generate.sh");
    }
}
