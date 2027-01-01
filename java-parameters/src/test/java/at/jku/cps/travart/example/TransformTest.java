package at.jku.cps.travart.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import picocli.CommandLine;

/**
 * Runs the program with different parameters. The results have to be the same as the
 * ones of the command line of TraVarT.
 */
class TransformTest {

    private static final Map<String, String> EXTENSIONS =
            Map.of("UVL", "uvl", "Kconfig", "Kconfig", "FeatureIDE", "xml", "DOPLER", "csv", "PPR-DSL", "dsl");

    @TempDir
    private Path folder;

    private final StringWriter errors = new StringWriter();

    private int run(Object... arguments) {
        return new CommandLine(new Transform())
                .setErr(new PrintWriter(errors, true))
                .execute(List.of(arguments).stream().map(Object::toString).toArray(String[]::new));
    }

    private static String expected(Object strategy, String sourceExtension, String targetExtension) throws Exception {
        return Files.readString(
                Path.of("../expected", strategy.toString(), "car." + sourceExtension + "." + targetExtension));
    }

    private static List<Arguments> transformations() {
        List<Arguments> result = new ArrayList<>();
        for (STRATEGY strategy : STRATEGY.values()) {
            for (String source : EXTENSIONS.keySet()) {
                for (String target : EXTENSIONS.keySet()) {
                    if (!source.equals(target)) {
                        result.add(Arguments.of(strategy, source, target));
                    }
                }
            }
        }
        return result;
    }

    @ParameterizedTest(name = "{0}: {1} to {2}")
    @MethodSource("transformations")
    void languagesFollowFromTheFileNames(STRATEGY strategy, String source, String target) throws Exception {
        Path result = folder.resolve("car." + EXTENSIONS.get(target));
        assertEquals(0, run("../models/car." + EXTENSIONS.get(source), result, "--strategy", strategy));
        // With ROUNDTRIP, the path of a Kconfig file is stored
        assertEquals(
                expected(strategy, EXTENSIONS.get(source), EXTENSIONS.get(target)),
                Files.readString(result).replace("../models/", "models/"));
    }

    /** Without the options, the program could not know the languages of these files. */
    @ParameterizedTest(name = "{0} to {1}")
    @CsvSource({"UVL, Kconfig", "Kconfig, FeatureIDE", "FeatureIDE, DOPLER", "DOPLER, PPR-DSL", "PPR-DSL, UVL"})
    void languagesAreGivenExplicitly(String source, String target) throws Exception {
        Path model = Files.copy(Path.of("../models/car." + EXTENSIONS.get(source)), folder.resolve("source.txt"));
        Path result = folder.resolve("target.txt");
        assertEquals(0, run(model, result, "--from", source, "--to", target));
        assertEquals(
                expected("ONE_WAY", EXTENSIONS.get(source), EXTENSIONS.get(target)),
                // The root of a PPR-DSL model has the name of the file
                Files.readString(result).replace("source_txt", "car_dsl"));
    }

    @Test
    void optionWinsOverTheFileExtension() throws Exception {
        Path model = Files.copy(Path.of("../models/car.uvl"), folder.resolve("car.csv"));
        Path result = folder.resolve("result.xml");
        assertEquals(0, run(model, result, "--from", "uvl", "--to", "kconfig"));
        assertEquals(expected("ONE_WAY", "uvl", "Kconfig"), Files.readString(result));
    }

    /** Kconfig files often have no other name. */
    @Test
    void fileIsOnlyCalledKconfig() throws Exception {
        Files.copy(Path.of("../models/car.Kconfig"), folder.resolve("Kconfig"));
        Path result = folder.resolve("new/folder/car.csv");
        assertEquals(0, run(folder.resolve("Kconfig"), result));
        assertEquals(expected("ONE_WAY", "Kconfig", "csv"), Files.readString(result));
    }

    /** They are the only sign that something was left out. Without the file log4j2.xml, they are hidden. */
    @Test
    void warningsAreShown() {
        assertTrue(LogManager.getLogger("at.jku.cps.travart").isWarnEnabled());
    }

    @ParameterizedTest
    @CsvSource({
        "car.uvl, result.txt, The language of",
        "car.uvl, result.csv --to foo, Unknown language: foo",
        "bike.uvl, result.csv, There is no file"
    })
    void messageForWrongParameters(String source, String target, String message) {
        List<String> arguments = new ArrayList<>(List.of("../models/" + source));
        arguments.addAll(List.of(target.split(" ")));
        arguments.set(1, folder.resolve(arguments.get(1)).toString());
        assertEquals(2, run(arguments.toArray()));
        assertTrue(errors.toString().startsWith(message), errors.toString());
        assertFalse(Files.exists(Path.of(arguments.get(1))));
    }
}
