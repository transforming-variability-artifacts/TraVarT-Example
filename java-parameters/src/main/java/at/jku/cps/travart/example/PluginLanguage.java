package at.jku.cps.travart.example;

import at.jku.cps.travart.core.common.ILanguage;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.common.IPlugin;
import at.jku.cps.travart.core.exception.NotSupportedVariabilityTypeException;
import de.vill.model.FeatureModel;
import java.io.IOException;
import java.nio.file.Path;

/**
 * A language with a plugin.
 *
 * @param <T> the class for the models of the language. It is only used in here, so that
 *            the program does not have to know it.
 */
record PluginLanguage<T>(IPlugin<T> plugin) implements Language {

    @Override
    public ILanguage<T> definition() {
        return plugin;
    }

    @Override
    public FeatureModel read(Path file, STRATEGY strategy) throws IOException, NotSupportedVariabilityTypeException {
        T model = Language.deserialize(plugin, file);
        return plugin.getTransformer().transform(model, file.getFileName().toString(), strategy, false);
    }

    @Override
    public void write(FeatureModel uvl, Path file, STRATEGY strategy)
            throws IOException, NotSupportedVariabilityTypeException {
        T model = plugin.getTransformer().transform(uvl, file.getFileName().toString(), strategy, false);
        plugin.getSerializer().serializeToFile(model, file);
    }
}
