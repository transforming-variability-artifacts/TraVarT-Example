package at.jku.cps.travart.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.junit.jupiter.api.Test;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.helpers.TraVarTUtils;
import de.kit.kastel.travart.fide.plugin.FeatureIdePluginImpl;
import de.vill.model.Feature;
import de.vill.model.FeatureModel;

/**
 * Runs the three programs and checks the files that they write.
 */
class ProgramTest {

	private static final String[] NO_ARGUMENTS = {};

	private static Set<String> featuresOf(FeatureModel model) {
		return TraVarTUtils.getFeatures(model).stream().map(Feature::getFeatureName).collect(Collectors.toSet());
	}

	@Test
	void transformFile() throws Exception {
		TransformFile.main(NO_ARGUMENTS);
		assertEquals(Files.readString(Path.of("../expected/ONE_WAY/car.Kconfig.csv")),
				Files.readString(Path.of("../results/car.Kconfig.csv")));
	}

	@Test
	void changeModel() throws Exception {
		ChangeModel.main(NO_ARGUMENTS);
		FeatureIdePluginImpl featureIde = new FeatureIdePluginImpl();
		FeatureModel sportscar = featureIde.getTransformer().transform(
				featureIde.getDeserializer().deserializeFromFile(Path.of("../results/sportscar.xml")), "sportscar",
				STRATEGY.ONE_WAY, false);
		assertTrue(featuresOf(sportscar).contains("SportMode"));
		assertTrue(new UVL().getSerializer().serialize(sportscar).contains("SportMode => Petrol"));
	}

	@Test
	void thereAndBack() throws Exception {
		ThereAndBack.main(NO_ARGUMENTS);
		UVL uvl = new UVL();
		assertEquals(featuresOf(uvl.getDeserializer().deserializeFromFile(Path.of("../models/car.uvl"))),
				featuresOf(uvl.getDeserializer().deserializeFromFile(Path.of("../results/car.uvl.Kconfig.uvl"))));
	}

	/** They are the only sign that something was left out. Without the file log4j2.xml, they are hidden. */
	@Test
	void warningsAreShown() {
		assertTrue(LogManager.getLogger("at.jku.cps.travart").isWarnEnabled());
	}
}
