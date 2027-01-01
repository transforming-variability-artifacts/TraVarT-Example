package at.jku.cps.travart.example;

import at.jku.cps.travart.core.basic.UVL;
import at.jku.cps.travart.core.common.ILanguage;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.exception.NotSupportedVariabilityTypeException;
import de.vill.model.FeatureModel;
import java.io.IOException;
import java.nio.file.Path;

/**
 * UVL is part of core and has no plugin. Nothing is transformed, so the strategy makes no difference.
 */
record UvlLanguage() implements Language {

    @Override
    public ILanguage<FeatureModel> definition() {
        return new UVL();
    }

    @Override
    public FeatureModel read(Path file, STRATEGY strategy) throws IOException, NotSupportedVariabilityTypeException {
        return Language.deserialize(definition(), file);
    }

    @Override
    public void write(FeatureModel uvl, Path file, STRATEGY strategy)
            throws IOException, NotSupportedVariabilityTypeException {
        definition().getSerializer().serializeToFile(uvl, file);
    }
}
