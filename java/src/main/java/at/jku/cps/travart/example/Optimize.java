package at.jku.cps.travart.example;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelOptimizer;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.optimize.DefaultCoreModelOptimizer;
import at.jku.cps.travart.plugin.ppr.dsl.PPRDSLIPluginImpl;
import de.vill.model.FeatureModel;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Transforms the car from the PPR-DSL to UVL, and then removes the constraints that the model does not need.
 */
public final class Optimize {

    private Optimize() {}

    public static void main(String[] args) throws Exception {
        Path source = Path.of("../models/car.dsl");
        Path target = Path.of("../results/optimized/car.dsl.uvl");

        PPRDSLIPluginImpl pprDsl = new PPRDSLIPluginImpl();
        FeatureModel car = pprDsl.getTransformer()
                .transform(pprDsl.getDeserializer().deserializeFromFile(source), "car.dsl", STRATEGY.ONE_WAY, false);
        System.out.println("Before: " + car.getOwnConstraints());

        // Changes the model, but not the allowed products
        DefaultCoreModelOptimizer.getInstance().optimize(car, IModelOptimizer.STRATEGY.CONSTRAINT);
        System.out.println("After:  " + car.getOwnConstraints());

        Files.createDirectories(target.getParent());
        new UVL().getSerializer().serializeToFile(car, target);
        System.out.println("Written: " + target);
    }
}
