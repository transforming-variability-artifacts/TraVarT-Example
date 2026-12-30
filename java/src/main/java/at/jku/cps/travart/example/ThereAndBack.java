package at.jku.cps.travart.example;

import java.nio.file.Files;
import java.nio.file.Path;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import de.kit.kastel.travart.kconfig.model.KconfigModel;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;

/**
 * Transforms a model to another language and back: UVL to Kconfig to UVL. The strategy
 * ROUNDTRIP stores additional information in the Kconfig file, so that the way back can
 * restore the model.
 */
public final class ThereAndBack {

	private ThereAndBack() {
	}

	public static void main(String[] args) throws Exception {
		Path source = Path.of("../models/car.uvl");
		Path there = Path.of("../results/car.uvl.Kconfig");
		Path back = Path.of("../results/car.uvl.Kconfig.uvl");
		Files.createDirectories(there.getParent());

		UVL uvl = new UVL();
		KconfigPluginImpl kconfig = new KconfigPluginImpl();

		// There
		FeatureModel car = uvl.getDeserializer().deserializeFromFile(source);
		KconfigModel kconfigModel = kconfig.getTransformer().transform(car, "car", STRATEGY.ROUNDTRIP, false);
		kconfig.getSerializer().serializeToFile(kconfigModel, there);
		System.out.println("Written: " + there);

		// Here, somebody could work with the Kconfig file

		// And back
		KconfigModel changedModel = kconfig.getDeserializer().deserializeFromFile(there);
		FeatureModel carAgain = kconfig.getTransformer().transform(changedModel, "car", STRATEGY.ROUNDTRIP, false);
		uvl.getSerializer().serializeToFile(carAgain, back);
		System.out.println("Written: " + back);
	}
}
