package at.jku.cps.travart.example;

import at.jku.cps.travart.core.common.IModelTransformer.STRATEGY;
import de.vill.model.FeatureModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;

/**
 * Transforms a file between any two languages. They are given with <code>--from</code>
 * and <code>--to</code>, or follow from the names of the files.
 */
@Command(
        name = "Transform",
        mixinStandardHelpOptions = true,
        sortOptions = false,
        description = "Transforms a variability model to another language.")
public final class Transform implements Callable<Integer> {

    @Parameters(index = "0", description = "The model to transform")
    private Path source;

    @Parameters(index = "1", description = "The file to write")
    private Path target;

    @Option(
            names = "--from",
            paramLabel = "<language>",
            description = "Language of the source: UVL, Kconfig, FeatureIDE, DOPLER or PPR-DSL. "
                    + "Without it, the file extension decides")
    private String from;

    @Option(
            names = "--to",
            paramLabel = "<language>",
            description = "Language of the target. Without it, the file extension decides")
    private String to;

    @Option(
            names = "--strategy",
            defaultValue = "ONE_WAY",
            description = "ONE_WAY or ROUNDTRIP. Default: ${DEFAULT-VALUE}")
    private STRATEGY strategy;

    @Spec
    private CommandSpec command;

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Transform()).execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    @Override
    public Integer call() throws Exception {
        if (!Files.isRegularFile(source)) {
            throw new ParameterException(command.commandLine(), "There is no file " + source);
        }
        Language sourceLanguage = findLanguage(from, source, "--from");
        Language targetLanguage = findLanguage(to, target, "--to");

        FeatureModel uvl = sourceLanguage.read(source, strategy);
        if (target.getParent() != null) {
            Files.createDirectories(target.getParent());
        }
        targetLanguage.write(uvl, target, strategy);

        System.out.printf("%s to %s, written: %s%n", sourceLanguage.name(), targetLanguage.name(), target);
        return 0;
    }

    /** The option wins over the file extension. */
    private Language findLanguage(String name, Path file, String option) {
        String known = Language.ALL.stream().map(Language::name).collect(Collectors.joining(", "));
        if (name != null) {
            return Language.byName(name)
                    .orElseThrow(() -> new ParameterException(
                            command.commandLine(), "Unknown language: " + name + " (known: " + known + ")"));
        }
        return Language.byFile(file)
                .orElseThrow(() -> new ParameterException(
                        command.commandLine(),
                        "The language of " + file + " is not clear. Please use " + option + " (known: " + known + ")"));
    }
}
