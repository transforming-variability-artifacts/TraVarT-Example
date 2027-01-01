package at.jku.cps.travart.example;

import at.jku.cps.travart.core.common.IDeserializer;
import at.jku.cps.travart.core.common.ILanguage;
import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import at.jku.cps.travart.core.exception.NotSupportedVariabilityTypeException;
import at.jku.cps.travart.plugin.ppr.dsl.PPRDSLIPluginImpl;
import de.kit.kastel.travart.fide.plugin.FeatureIdePluginImpl;
import de.kit.kastel.travart.kconfig.plugin.KconfigPluginImpl;
import de.vill.model.FeatureModel;
import edu.kit.travart.dopler.plugin.DoplerPluginImpl;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * A language that is chosen while the program runs. Every language has its own class
 * for its models. This interface hides it: the program only sees files and UVL models.
 */
public interface Language {

    /** All languages that the program knows. For another plugin, add it here and in the <code>pom.xml</code>. */
    List<Language> ALL = List.of(
            new UvlLanguage(),
            new PluginLanguage<>(new KconfigPluginImpl()),
            new PluginLanguage<>(new FeatureIdePluginImpl()),
            new PluginLanguage<>(new DoplerPluginImpl()),
            new PluginLanguage<>(new PPRDSLIPluginImpl()));

    /** Core or a plugin, which knows the name and the file extensions of the language. */
    ILanguage<?> definition();

    /** Reads a file and transforms it to UVL. */
    FeatureModel read(Path file, STRATEGY strategy) throws IOException, NotSupportedVariabilityTypeException;

    /** Transforms a UVL model and writes it to a file. */
    void write(FeatureModel uvl, Path file, STRATEGY strategy) throws IOException, NotSupportedVariabilityTypeException;

    default String name() {
        return definition().getAbbreviation();
    }

    /** Finds a language by its name, for example <code>Kconfig</code>. */
    static Optional<Language> byName(String name) {
        return ALL.stream()
                .filter(language -> language.name().equalsIgnoreCase(name))
                .findFirst();
    }

    /** Finds a language by the extension of a file, for example <code>car.Kconfig</code>. */
    static Optional<Language> byFile(Path file) {
        return ALL.stream()
                .filter(language -> hasExtensionOf(language.definition(), file))
                .findFirst();
    }

    private static boolean hasExtensionOf(ILanguage<?> language, Path file) {
        // With the dot, the name "Kconfig" also has the extension ".Kconfig"
        String name = "." + file.getFileName();
        for (String extension : language.getSupportedFileExtensions()) {
            if (name.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Reads a file of a language, whatever its name is. With another extension, only the
     * text is read, so the <code>source</code> lines of a Kconfig file have no effect.
     */
    static <T> T deserialize(ILanguage<T> language, Path file)
            throws IOException, NotSupportedVariabilityTypeException {
        IDeserializer<T> deserializer = language.getDeserializer();
        if (hasExtensionOf(language, file)) {
            return deserializer.deserializeFromFile(file);
        }
        // A deserializer only accepts files with the extension of its language, but every text
        return deserializer.deserialize(
                Files.readString(file),
                deserializer.supportedFormats().iterator().next());
    }
}
