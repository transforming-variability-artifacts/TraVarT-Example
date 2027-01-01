package at.jku.cps.travart.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.common.IPlugin;
import at.jku.cps.travart.plugin.ppr.dsl.PPRDSLIPluginImpl;
import de.kit.kastel.travart.fide.plugin.FeatureIdePluginImpl;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;
import edu.kit.travart.dopler.plugin.DoplerPluginImpl;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Transforms the car from every language to all others, with both strategies. The
 * results have to be the same as the ones of the command line.
 */
class TransformationTest {

    private static final String UVL_EXTENSION = "uvl";
    private static final Map<String, IPlugin<?>> PLUGINS = Map.of(
            "Kconfig",
            new KconfigPluginImpl(),
            "xml",
            new FeatureIdePluginImpl(),
            "csv",
            new DoplerPluginImpl(),
            "dsl",
            new PPRDSLIPluginImpl());

    private static List<Arguments> transformations() {
        List<String> extensions = List.of(UVL_EXTENSION, "Kconfig", "xml", "csv", "dsl");
        List<Arguments> result = new ArrayList<>();
        for (STRATEGY strategy : STRATEGY.values()) {
            for (String source : extensions) {
                for (String target : extensions) {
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
    void resultIsTheSameAsOnTheCommandLine(STRATEGY strategy, String source, String target) throws Exception {
        Path file = Path.of("../models/car." + source);
        FeatureModel uvl = source.equals(UVL_EXTENSION)
                ? new UVL().getDeserializer().deserializeFromFile(file)
                : toUvl(PLUGINS.get(source), file, strategy);
        String result = target.equals(UVL_EXTENSION)
                ? new UVL().getSerializer().serialize(uvl)
                : fromUvl(PLUGINS.get(target), uvl, strategy);

        Path expected = Path.of("../expected", strategy.name(), "car." + source + "." + target);
        // With ROUNDTRIP, the path of a Kconfig file is stored. The command line has another working directory.
        assertEquals(Files.readString(expected), result.replace("../models/", "models/"));
    }

    private static <T> FeatureModel toUvl(IPlugin<T> plugin, Path file, STRATEGY strategy) throws Exception {
        T model = plugin.getDeserializer().deserializeFromFile(file);
        return plugin.getTransformer().transform(model, file.getFileName().toString(), strategy, false);
    }

    private static <T> String fromUvl(IPlugin<T> plugin, FeatureModel uvl, STRATEGY strategy) throws Exception {
        T model = plugin.getTransformer().transform(uvl, "car", strategy, false);
        return plugin.getSerializer().serialize(model);
    }
}
