package at.jku.cps.travart.example;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.common.IObservableTransformer;
import at.jku.cps.travart.core.common.ITransformationObserver;
import de.kit.kastel.travart.kconfig.model.KconfigModel;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;
import java.nio.file.Path;

/**
 * Shows what happens during a transformation from UVL to Kconfig. The command
 * <code>measure</code> uses the same way to count.
 */
public final class Observe {

    private Observe() {}

    /** Is told by the transformer what it does. */
    private static final class Printer implements ITransformationObserver {

        @Override
        public void elementAdded(String name) {
            System.out.println("New symbol or choice: " + name);
        }

        @Override
        public void elementSplit(String name) {
            System.out.println("Needs more than one element: " + name);
        }

        @Override
        public void constraintAdded(String name) {
            System.out.println("Needs an additional constraint: " + name);
        }
    }

    public static void main(String[] args) throws Exception {
        FeatureModel car = new UVL().getDeserializer().deserializeFromFile(Path.of("../models/car.uvl"));
        IModelTransformer<KconfigModel> transformer = new KconfigPluginImpl().getTransformer();

        // Not every transformer tells what it does
        if (transformer instanceof IObservableTransformer observable) {
            observable.setObserver(new Printer());
        }

        transformer.transform(car, "car", STRATEGY.ONE_WAY, false);
    }
}
