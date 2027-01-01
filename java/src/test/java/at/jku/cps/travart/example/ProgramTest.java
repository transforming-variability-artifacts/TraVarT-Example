package at.jku.cps.travart.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.helpers.TraVarTUtils;
import de.kit.kastel.travart.fide.plugin.FeatureIdePluginImpl;
import de.vill.model.Feature;
import de.vill.model.FeatureModel;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.Test;

/**
 * Runs the programs and checks what they write.
 */
class ProgramTest {

    private static final String[] NO_ARGUMENTS = {};

    private static Set<String> featuresOf(FeatureModel model) {
        return TraVarTUtils.getFeatures(model).stream()
                .map(Feature::getFeatureName)
                .collect(Collectors.toSet());
    }

    @Test
    void oneWay() throws Exception {
        OneWay.main(NO_ARGUMENTS);
        assertEquals(
                Files.readString(Path.of("../expected/ONE_WAY/car.Kconfig.csv")),
                Files.readString(Path.of("../results/car.Kconfig.csv")));
    }

    @Test
    void changeModel() throws Exception {
        ChangeModel.main(NO_ARGUMENTS);
        FeatureIdePluginImpl featureIde = new FeatureIdePluginImpl();
        FeatureModel sportscar = featureIde
                .getTransformer()
                .transform(
                        featureIde.getDeserializer().deserializeFromFile(Path.of("../results/sportscar.xml")),
                        "sportscar",
                        STRATEGY.ONE_WAY,
                        false);
        assertTrue(featuresOf(sportscar).contains("SportMode"));
        assertTrue(new UVL().getSerializer().serialize(sportscar).contains("SportMode => Petrol"));
    }

    @Test
    void roundtrip() throws Exception {
        Roundtrip.main(NO_ARGUMENTS);
        UVL uvl = new UVL();
        assertEquals(
                featuresOf(uvl.getDeserializer().deserializeFromFile(Path.of("../models/car.uvl"))),
                featuresOf(uvl.getDeserializer().deserializeFromFile(Path.of("../results/car.uvl.Kconfig.uvl"))));
    }

    /** A program of the example. */
    private interface Program {
        void main(String[] args) throws Exception;
    }

    /** Runs a program and returns the lines that it prints. */
    private static List<String> outputOf(Program program) throws Exception {
        PrintStream console = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            program.main(NO_ARGUMENTS);
        } finally {
            System.setOut(console);
        }
        return output.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    void observe() throws Exception {
        List<String> lines = outputOf(Observe::main);
        assertTrue(
                lines.containsAll(List.of(
                        "New symbol or choice: Towbar",
                        "Needs more than one element: Engine",
                        "Needs an additional constraint: Radio")),
                lines.toString());
    }

    @Test
    void measure() throws Exception {
        List<String> lines = outputOf(Measure::main);
        assertEquals(
                List.of("complexity = 3", "initialSize = 8", "expectedDiff = 9", "finalSize = 9"), lines.subList(0, 4));
        assertTrue(lines.get(4).startsWith("transformationTime = "), lines.toString());
    }

    @Test
    void optimize() throws Exception {
        List<String> lines = outputOf(Optimize::main);
        assertEquals("After:  [Towbar => Petrol]", lines.get(1));
        assertEquals(
                Files.readString(Path.of("../expected/optimized/car.dsl.uvl")),
                Files.readString(Path.of("../results/optimized/car.dsl.uvl")));
    }

    /** They are the only sign that something was left out. Without the file log4j2.xml, they are hidden. */
    @Test
    void warningsAreShown() {
        assertTrue(LogManager.getLogger("at.jku.cps.travart").isWarnEnabled());
    }
}
