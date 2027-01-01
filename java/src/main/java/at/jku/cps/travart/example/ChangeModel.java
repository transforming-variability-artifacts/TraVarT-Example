package at.jku.cps.travart.example;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.factory.impl.CoreModelFactory;
import at.jku.cps.travart.core.helpers.TraVarTUtils;
import de.kit.kastel.travart.fide.plugin.FeatureIdePluginImpl;
import de.vill.model.Feature;
import de.vill.model.FeatureModel;
import de.vill.model.Group.GroupType;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Changes a model before it is written in another language. This is only possible in Java,
 * and not on the command line: the car gets a sport mode, which needs the petrol engine.
 */
public final class ChangeModel {

    private ChangeModel() {}

    public static void main(String[] args) throws Exception {
        Path source = Path.of("../models/car.uvl");
        Path target = Path.of("../results/sportscar.xml");

        // UVL is part of core, so no plugin is needed to read it
        FeatureModel car = new UVL().getDeserializer().deserializeFromFile(source);

        addSportMode(car);

        FeatureIdePluginImpl featureIde = new FeatureIdePluginImpl();
        var featureIdeModel = featureIde.getTransformer().transform(car, "sportscar", STRATEGY.ONE_WAY, false);
        Files.createDirectories(target.getParent());
        featureIde.getSerializer().serializeToFile(featureIdeModel, target);
        System.out.println("Written: " + target);
    }

    static void addSportMode(FeatureModel car) {
        CoreModelFactory factory = CoreModelFactory.getInstance();

        // An optional feature below the root
        Feature sportMode = factory.createFeature("SportMode");
        TraVarTUtils.addFeature(car, sportMode);
        TraVarTUtils.addToGroup(car, sportMode, car.getRootFeature(), GroupType.OPTIONAL, 0);

        // The constraint SportMode => Petrol
        TraVarTUtils.addOwnConstraint(
                car,
                factory.createImplicationConstraint(
                        factory.createLiteralConstraint("SportMode"), factory.createLiteralConstraint("Petrol")));
    }
}
