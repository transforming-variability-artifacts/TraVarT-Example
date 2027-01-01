package at.jku.cps.travart.example;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import de.kit.kastel.travart.kconfig.model.KconfigModel;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Transforms a model to another language and back: UVL to Kconfig to UVL. The strategy
 * ROUNDTRIP stores additional information in the Kconfig file, so that the way back can
 * restore the model.
 */
public final class Roundtrip {

    private Roundtrip() {}

    public static void main(String[] args) throws Exception {
        Path source = Path.of("../models/car.uvl");
        Path kconfigFile = Path.of("../results/car.uvl.Kconfig");
        Path result = Path.of("../results/car.uvl.Kconfig.uvl");
        Files.createDirectories(kconfigFile.getParent());

        UVL uvl = new UVL();
        KconfigPluginImpl kconfig = new KconfigPluginImpl();

        // 1. UVL to Kconfig
        FeatureModel car = uvl.getDeserializer().deserializeFromFile(source);
        KconfigModel kconfigModel = kconfig.getTransformer().transform(car, "car", STRATEGY.ROUNDTRIP, false);
        kconfig.getSerializer().serializeToFile(kconfigModel, kconfigFile);
        System.out.println("Written: " + kconfigFile);

        // 2. Here, somebody could work with the Kconfig file

        // 3. Kconfig to UVL
        KconfigModel changedModel = kconfig.getDeserializer().deserializeFromFile(kconfigFile);
        FeatureModel carAgain = kconfig.getTransformer().transform(changedModel, "car", STRATEGY.ROUNDTRIP, false);
        uvl.getSerializer().serializeToFile(carAgain, result);
        System.out.println("Written: " + result);
    }
}
