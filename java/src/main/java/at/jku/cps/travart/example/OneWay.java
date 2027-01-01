package at.jku.cps.travart.example;

import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import de.kit.kastel.travart.kconfig.model.KconfigModel;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;
import edu.kit.dopler.model.Dopler;
import edu.kit.travart.dopler.plugin.DoplerPluginImpl;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Transforms a file from one language to another: Kconfig to DOPLER. The result of the
 * strategy ONE_WAY is used on its own, it is not intended to be transformed back.
 */
public final class OneWay {

    private OneWay() {}

    public static void main(String[] args) throws Exception {
        Path source = Path.of("../models/car.Kconfig");
        Path target = Path.of("../results/car.Kconfig.csv");

        // A plugin reads, transforms and writes the models of one language
        KconfigPluginImpl kconfig = new KconfigPluginImpl();
        DoplerPluginImpl dopler = new DoplerPluginImpl();

        // 1. Read the Kconfig file
        KconfigModel kconfigModel = kconfig.getDeserializer().deserializeFromFile(source);

        // 2. Kconfig to UVL. The last argument says whether another transformation follows.
        FeatureModel uvl = kconfig.getTransformer().transform(kconfigModel, "car", STRATEGY.ONE_WAY, false);

        // 3. UVL to DOPLER
        Dopler decisionModel = dopler.getTransformer().transform(uvl, "car", STRATEGY.ONE_WAY, false);

        // 4. Write the DOPLER file
        Files.createDirectories(target.getParent());
        dopler.getSerializer().serializeToFile(decisionModel, target);
        System.out.println("Written: " + target);
    }
}
