package at.jku.cps.travart.example;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.measurement.Measurement;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;
import java.nio.file.Path;

/**
 * Measures the transformation from UVL to Kconfig in a Java program. For many models,
 * use the command <code>measure</code> of the command line.
 */
public final class Measure {

    private Measure() {}

    public static void main(String[] args) throws Exception {
        FeatureModel car = new UVL().getDeserializer().deserializeFromFile(Path.of("../models/car.uvl"));
        KconfigPluginImpl kconfig = new KconfigPluginImpl();

        // The first transformations are slow, because Java has just started
        for (int i = 0; i < 1000; i++) {
            kconfig.getTransformer().transform(car, "car", STRATEGY.ONE_WAY, false);
        }

        // Transforms the model like the transformer, and measures it
        Measurement measurement = new Measurement();
        measurement.transform(kconfig, car, "car", STRATEGY.ONE_WAY);
        measurement.getResults().forEach((name, value) -> System.out.println(name + " = " + value));
    }
}
