# TraVarT Example

This repository shows how to transform variability models with [TraVarT](https://github.com/transforming-variability-artifacts/TraVarT), on the command line and in Java.
It contains the same car in five languages, scripts and Java programs to transform it into each other language, and the expected results.

- [What is TraVarT?](#what-is-travart)
- [The Repositories](#the-repositories)
- [Getting Started](#getting-started)
- [Transform a Model](#transform-a-model)
- [What Happens in a Transformation](#what-happens-in-a-transformation)
- [The Car](#the-car)
- [One Way or Roundtrip](#one-way-or-roundtrip)
- [Optimize a Model](#optimize-a-model)
- [What the Scripts Do](#what-the-scripts-do)
- [Use TraVarT in Java](#use-travart-in-java)
- [Folders](#folders)
- [Publications](#publications)

## What is TraVarT?
A product line has many products with common and different parts, e.g., cars with different engines. A variability model describes which parts there are and which combinations are allowed. There are many languages for such models, and many tools only understand one of them.

TraVarT transforms a model from one language to another. The most important rule: **the allowed products stay the same.** The structure of the model can change, because every language has its own way to describe the products. If the target language cannot express something, TraVarT shows a warning.

The [Universal Variability Language (UVL)](https://doi.org/10.1016/j.jss.2024.112326) is in the middle of every transformation. So each language only needs a transformation to UVL and back, and not one for every other language:

```mermaid
flowchart LR
    K[Kconfig] <--> U((UVL))
    F[FeatureIDE] <--> U
    U <--> D[DOPLER]
    P[PPR-DSL] <--> U
```

## The Repositories
TraVarT has a core, a command line, and a plugin for every language except UVL:

|Repository|What it does|
|----------|------------|
|[TraVarT](https://github.com/transforming-variability-artifacts/TraVarT)|The core, which reads and writes UVL and finds the plugins, the command line, and optional modules to measure transformations and to optimize models|
|[TraVarT-Kconfig-Language](https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language)|Plugin for [Kconfig](https://docs.kernel.org/kbuild/kconfig-language.html), the language that configures the Linux kernel|
|[TraVarT-FeatureIDEPlugin](https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin)|Plugin for the feature models of [FeatureIDE](https://featureide.github.io/), a tool for product lines in Eclipse|
|[TraVarT-DOPLERPlugin](https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin)|Plugin for DOPLER decision models. They describe a product line as questions to the user|
|[TraVarT-DOPLER-Analysis](https://github.com/transforming-variability-artifacts/TraVarT-DOPLER-Analysis)|Library that the DOPLER plugin uses to read and write its models. On its own, it analyzes decision models with solvers|
|[TraVarT-PPR-DSLPlugin](https://github.com/transforming-variability-artifacts/TraVarT-PPR-DSLPlugin)|Plugin for the PPR-DSL. It describes the products of a factory, the processes that build them, and the resources that the processes need|

More models to try: [DOPLER-models](https://github.com/transforming-variability-artifacts/DOPLER-models), and the [case studies](https://github.com/transforming-variability-artifacts/TraVarT-PPR-DSLPlugin/tree/main/src/test/resources/cpps-var-case-studies) of the PPR-DSL plugin.

## Getting Started
You need Git, Maven and JDK 25 or newer. The scripts run on macOS and Linux.

1. Clone these repositories into the same folder:

   ```
   git clone https://github.com/transforming-variability-artifacts/TraVarT.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-DOPLER-Analysis.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-PPR-DSLPlugin.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-Example.git
   ```

   If the repositories are in another folder than this one, write it into the variable `TRAVART_REPOSITORIES`.
2. Build everything: `./setup.sh`. Run it again after every change in one of the repositories.
3. Check that it works: `./check.sh`. The last line has to be `40 of 40 transformations and 4 of 4 optimized models are as expected.`

## Transform a Model

```
./transform.sh models/car.uvl Kconfig
```

The result is `results/car.uvl.Kconfig`. The second argument is the target language: `UVL`, `Kconfig`, `FeatureIDE`, `DOPLER` or `PPR-DSL`. The source language follows from the name of the file:

|Language|File|Example|
|--------|----|-------|
|UVL|`.uvl`|[car.uvl](models/car.uvl)|
|Kconfig|`Kconfig` or `.Kconfig`|[car.Kconfig](models/car.Kconfig)|
|FeatureIDE|`.xml`|[car.xml](models/car.xml)|
|DOPLER|`.csv`|[car.csv](models/car.csv)|
|PPR-DSL|`.dsl`|[car.dsl](models/car.dsl)|

All other arguments are options of TraVarT, for example:

|Option|Meaning|
|------|-------|
|`--strategy ROUNDTRIP`|The result can be transformed back, see [One Way or Roundtrip](#one-way-or-roundtrip)|
|`--timeout 60`|Stop after 60 seconds instead of 5, for large models|
|`-v`|Show what happens|

**Your own models:** put them into the folder `my-models`. Git ignores its content.

**All commands of TraVarT:** use `./travart.sh`, e.g., `./travart.sh plugin` for the list of plugins or `./travart.sh help transform` for all options. They are described [here](https://github.com/transforming-variability-artifacts/TraVarT/blob/main/docs/CommandLine.md).

## What Happens in a Transformation
For example, `./transform.sh models/car.Kconfig DOPLER` runs these steps:

1. **Read:** the Kconfig plugin reads the file and creates a Kconfig model.
2. **To UVL:** the Kconfig plugin transforms it to a UVL model.
3. **From UVL:** the DOPLER plugin transforms the UVL model to a decision model.
4. **Write:** the DOPLER plugin writes the decision model to `results/car.Kconfig.csv`.

If the source or the target is UVL, only one plugin is needed.

The transformations follow fixed rules. They are described with examples in the repositories of the plugins:

|Plugin|To UVL|From UVL|
|------|------|--------|
|Kconfig|[Kconfig to UVL](https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language/blob/main/docs/KconfigToUVL.md)|[UVL to Kconfig](https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language/blob/main/docs/UVLToKconfig.md)|
|FeatureIDE|[FeatureIDE to UVL](https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin/blob/master/docs/FeatureIDEToUVL.md)|[UVL to FeatureIDE](https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin/blob/master/docs/UVLToFeatureIDE.md)|
|DOPLER|[DOPLER to UVL](https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin#transformation-from-dopler-decision-model-to-uvl-feature-model)|[UVL to DOPLER](https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin#transformation-from-uvl-feature-model-to-dopler-decision-model)|
|PPR-DSL|[PPR-DSL to UVL](https://github.com/transforming-variability-artifacts/TraVarT-PPR-DSLPlugin/blob/main/docs/PprDslToUVL.md)|[UVL to PPR-DSL](https://github.com/transforming-variability-artifacts/TraVarT-PPR-DSLPlugin/blob/main/docs/UVLToPprDsl.md)|

## The Car
The car has a petrol or an electric engine, and optionally a radio with Bluetooth, USB or both. Only a car with a petrol engine can have a towbar.
These are 12 different cars, in all five models and in all results.

Each language describes this in its own way:

|Part of the car|[UVL](models/car.uvl)|[Kconfig](models/car.Kconfig)|[FeatureIDE](models/car.xml)|[DOPLER](models/car.csv)|[PPR-DSL](models/car.dsl)|
|---|---|---|---|---|---|
|Petrol or electric|`alternative` group|`choice`|`<alt>`|`Enumeration` with the cardinality `1:1`|both implement the abstract `Engine` and exclude each other|
|Radio is optional|`optional` group|`bool`|`<feature>` or group without `mandatory="true"`|`Boolean`|the product `Car` does not require it|
|Bluetooth, USB or both|`or` group|two `bool`, USB is switched on without Bluetooth|`<or>`|`Enumeration` with the cardinality `1:2`|both implement the abstract `Radio`|
|Towbar only with petrol|`Towbar => Petrol`|`depends on Petrol`|`<imp>` with `Towbar` and `Petrol`|`if (Towbar) {Engine = Petrol;}`|`requires: ["Petrol"]`|

The PPR-DSL can also describe how a car is built. This car has only products, because the other languages have no processes and resources.

The or group shows why the structure can change: Kconfig has no such group. Therefore, the plugin writes two single options and a condition that allows the same cars.

## One Way or Roundtrip
There are two strategies:

|Strategy|Result|Use it to|
|--------|------|---------|
|`ONE_WAY` (default)|Can be used on its own in the target language. It is not intended to be transformed back|switch to another language or tool|
|`ROUNDTRIP`|Contains additional information, so that it can be transformed back|work on a model in another language for a while, and then return|

The additional information looks different in each language: in Kconfig, there are comments such as `# travart: or Radio`, in DOPLER, there are additional decisions such as `Car#`, in the PPR-DSL, there are attributes such as `uvlGroup`, and in UVL, there are attributes such as `doplerQuestion`. Compare [ONE_WAY/car.uvl.csv](expected/ONE_WAY/car.uvl.csv) and [ROUNDTRIP/car.uvl.csv](expected/ROUNDTRIP/car.uvl.csv).
With both strategies, the allowed products stay the same.

A roundtrip on the command line:

```
./transform.sh models/car.uvl Kconfig --strategy ROUNDTRIP
./transform.sh results/car.uvl.Kconfig UVL --strategy ROUNDTRIP
```

The second result is `results/car.uvl.Kconfig.uvl`. It has the same features and groups as `models/car.uvl`, and one more constraint. This constraint only repeats the or group, so it does not change the allowed cars.

## Measure a Transformation
How long does a transformation take, and how much does a model grow?

```
./measure.sh models UVL Kconfig
```

This measures the transformation of all UVL models in the folder `models` to Kconfig. Instead of a folder, you can also use one model. The next two arguments are the source and the target language, all others are options of TraVarT, e.g., `--strategy ROUNDTRIP`.

The script writes one line for each model into `results/times-UVL-Kconfig.csv`. For the car, it looks like this (your times are different):

|fileName|targetType|result|deserializationTime|complexity|initialSize|expectedDiff|finalSize|transformationTime|
|---|---|---|---|---|---|---|---|---|
|car.uvl|Kconfig|SUCCESS|81913|3|8|9|9|113319|

- **Time:** reading the model took 82 ms, and the transformation 113 ms. All times are in microseconds.
- **Size:** the 8 features became 9 elements in Kconfig (`initialSize`, `finalSize`), because the `alternative` group needs a `choice`. The plugin reported 9 new elements (`expectedDiff`).
- **Complexity:** in 3 places, Kconfig needs more than UVL: the choice, a condition for the or group, and a condition for the mandatory engine.

An empty cell means that the plugin does not report this value. Only the Kconfig plugin reports `complexity` and `expectedDiff`, for UVL to Kconfig with `ONE_WAY`.

**For real measurements,** use many models in one folder: the first transformations are always slower, because Java has just started. For large models, add `--timeout 60`. The script starts with an empty file every time. If you want to continue a measurement that was stopped, use `./travart.sh measure` directly, which skips the models that are already in the file.

All columns and options are described [here](https://github.com/transforming-variability-artifacts/TraVarT/blob/main/docs/Measurement.md), and also how a plugin supports it.

## Optimize a Model
After a transformation, a UVL model can have constraints that it does not need. The transformations do not remove them, so that they stay fast. The optimizer does this in a separate, optional step:

```
./transform.sh models/car.dsl UVL
./optimize.sh results/car.dsl.uvl
```

The result is `results/optimized/car.dsl.uvl`. The last command also shows what changed: `car.dsl.uvl: features 11 -> 11, constraints 3 -> 1`.

In the PPR-DSL, the engines only say that they exclude each other. The optimizer finds out that they are an `alternative` group, so two constraints are not needed any more:

|Before: [ONE_WAY/car.dsl.uvl](expected/ONE_WAY/car.dsl.uvl)|After: [optimized/car.dsl.uvl](expected/optimized/car.dsl.uvl)|
|---|---|
|<pre>Engine {abstract true}<br>    or<br>        Electric<br>        Petrol<br><br>constraints<br>    Electric => !(Petrol)<br>    Petrol => !(Electric)<br>    Towbar => Petrol</pre>|<pre>Engine {abstract true}<br>    alternative<br>        Electric<br>        Petrol<br><br>constraints<br>    Towbar => Petrol</pre>|

The results of the four languages, transformed to UVL with `ONE_WAY`:

|From|Constraints before|After|What changed|
|----|---|---|---|
|PPR-DSL|3|1|The engines become an `alternative` group|
|Kconfig|1|0|Bluetooth and USB become an `or` group. Kconfig has no such group, so it was a constraint|
|FeatureIDE, DOPLER|1|1|Nothing, the constraint of the towbar is needed|

**The 12 cars stay the same**, because a solver checks every change. For larger models, the difference is larger: the case study [truck](https://github.com/transforming-variability-artifacts/TraVarT-PPR-DSLPlugin/tree/main/src/test/resources/cpps-var-case-studies) has 85 constraints before, and 9 after.

You can also optimize all UVL models in a folder, e.g., `./optimize.sh expected/ONE_WAY`. By default, features that can never be selected are removed too. With `--strategy CONSTRAINT`, all features stay. More about it is described [here](https://github.com/transforming-variability-artifacts/TraVarT/blob/main/docs/Optimizer.md).

## What the Scripts Do

|Script|What it does|
|------|------------|
|`setup.sh`|Builds TraVarT, the DOPLER library and the plugins with Maven, without their tests. Then it puts everything together in `target/travart`|
|`transform.sh`|Transforms one model. It finds the source language from the file name and writes the result to `results`|
|`measure.sh`|Measures the transformation of a model or a folder, and writes the results to `results/times-<from>-<to>.csv`|
|`optimize.sh`|Optimizes a UVL model or a folder, and writes the results to `results/optimized`|
|`check.sh`|Transforms the car from every language to all others with both strategies (40 transformations), optimizes the four UVL results of `ONE_WAY`, and compares everything with `expected`|
|`travart.sh`|Runs the command line of TraVarT with all plugins|

When a transformation was changed on purpose, `./check.sh --update` stores the new results in `expected`. Look at the differences before you commit them.

## Use TraVarT in Java
In a Java program, you can look at the model between two steps, change it, or use TraVarT as a part of your own tool. There are two Maven projects:

|Folder|What it shows|
|------|-------------|
|[java](java)|Six small programs with fixed languages. Start here|
|[java-parameters](java-parameters)|One program that gets the files and the languages as parameters|

### Run the Programs
1. Run `./setup.sh`. It installs the core and the plugins in your local Maven repository, where the programs find them.
2. Go to the folder and start a program. The results are in the folder `results`:

   ```
   cd java
   mvn -q compile exec:java -Dexec.mainClass=at.jku.cps.travart.example.OneWay
   ```
3. Run the tests with `mvn verify`. They also do all 40 transformations, and the results have to be the same as on the command line.

In an IDE, open the folder `java` or `java-parameters` as a Maven project, and use it as the working directory.

**Warnings:** when something cannot be transformed, TraVarT writes a warning, for example `FeatureIDE cannot store the attributes [cost], they are lost`. A Java program only shows them if it has a configuration for Log4j. In both projects, this is the file [log4j2.xml](java/src/main/resources/log4j2.xml).

### Step by Step: One Way
[OneWay](java/src/main/java/at/jku/cps/travart/example/OneWay.java) transforms `models/car.Kconfig` to DOPLER with the strategy `ONE_WAY`. These are the four steps from [What Happens in a Transformation](#what-happens-in-a-transformation).

**Preparation:** create one plugin for each language. A plugin gives you a deserializer (reads files), a transformer (to UVL and back) and a serializer (writes files).

```java
KconfigPluginImpl kconfig = new KconfigPluginImpl();
DoplerPluginImpl dopler = new DoplerPluginImpl();
```

**1. Read** the file. The result is a model with the elements of Kconfig, such as symbols and choices.

```java
KconfigModel kconfigModel = kconfig.getDeserializer().deserializeFromFile(source);
```

**2. To UVL.** The arguments are the model, a name for it, and the [strategy](#one-way-or-roundtrip). The last one says whether another transformation follows. The plugins do not use it, it is always `false` here.

```java
FeatureModel uvl = kconfig.getTransformer().transform(kconfigModel, "car", STRATEGY.ONE_WAY, false);
```

**3. From UVL.** The method has the same name, but now it gets a UVL model and returns a decision model.

```java
Dopler decisionModel = dopler.getTransformer().transform(uvl, "car", STRATEGY.ONE_WAY, false);
```

**4. Write** the file.

```java
dopler.getSerializer().serializeToFile(decisionModel, target);
```

The result is `results/car.Kconfig.csv`.

### Step by Step: Change a Model
[ChangeModel](java/src/main/java/at/jku/cps/travart/example/ChangeModel.java) adds a sport mode to the car, which needs the petrol engine. This is not possible on the command line.

1. **Read** `models/car.uvl`. UVL is part of the core, so `new UVL()` is used instead of a plugin, and nothing has to be transformed.
2. **Create the feature** and add it to the model, as an optional feature below the root:

   ```java
   Feature sportMode = factory.createFeature("SportMode");
   TraVarTUtils.addFeature(car, sportMode);
   TraVarTUtils.addToGroup(car, sportMode, car.getRootFeature(), GroupType.OPTIONAL, 0);
   ```
3. **Add the constraint** `SportMode => Petrol`:

   ```java
   TraVarTUtils.addOwnConstraint(car, factory.createImplicationConstraint(
           factory.createLiteralConstraint("SportMode"), factory.createLiteralConstraint("Petrol")));
   ```
4. **Transform and write** the changed model with the FeatureIDE plugin.

The result is `results/sportscar.xml`. The file `models/car.uvl` does not change.

You can change a model from every language in this way: after the step "To UVL", it is always a UVL model.

### Step by Step: Roundtrip
[Roundtrip](java/src/main/java/at/jku/cps/travart/example/Roundtrip.java) transforms the car from UVL to Kconfig and back, with the strategy `ROUNDTRIP`.

1. **UVL to Kconfig:** read `models/car.uvl`, transform it with `STRATEGY.ROUNDTRIP`, and write `results/car.uvl.Kconfig`. The file has comments that start with `# travart:`.
2. **In between,** somebody could work with the Kconfig file.
3. **Kconfig to UVL:** read the Kconfig file, transform it with `STRATEGY.ROUNDTRIP`, and write `results/car.uvl.Kconfig.uvl`.

Both directions need `ROUNDTRIP`: the first one writes the additional information, and the second one uses it.

### Step by Step: Observe a Transformation
[Observe](java/src/main/java/at/jku/cps/travart/example/Observe.java) shows what the Kconfig plugin does with the car. The command `measure` counts in the same way.

1. **Write an observer.** It has three methods, and you only need the ones that interest you:

   ```java
   class Printer implements ITransformationObserver {
       @Override
       public void elementAdded(String name) {
           System.out.println("New symbol or choice: " + name);
       }
       // also: elementSplit(name) and constraintAdded(name)
   }
   ```
2. **Give it to the transformer** before the transformation. Not every transformer supports this:

   ```java
   if (transformer instanceof IObservableTransformer observable) {
       observable.setObserver(new Printer());
   }
   ```
3. **Transform** as usual. The program prints, for example, `Needs more than one element: Engine`, because the group below `Engine` becomes a `choice`.

If you write your own plugin, implement `IObservableTransformer` in its transformer. How this works is described [here](https://github.com/transforming-variability-artifacts/TraVarT/blob/main/docs/Measurement.md#what-a-plugin-has-to-do).

### Step by Step: Measure a Transformation
[Measure](java/src/main/java/at/jku/cps/travart/example/Measure.java) measures one transformation without the command line. For many models, use `./measure.sh` instead, see [Measure a Transformation](#measure-a-transformation).

1. **Dependency:** the program needs `travart-measurement`, in addition to `travart-core`.
2. **Warm up:** transform the car 1,000 times, because the first transformations are slow. Compare the result with the one of `./measure.sh`, which measures the first transformation.
3. **Measure:** a `Measurement` uses the plugin to transform the model, and stores the results:

   ```java
   Measurement measurement = new Measurement();
   measurement.transform(kconfig, car, "car", STRATEGY.ONE_WAY);
   measurement.getResults(); // e.g., transformationTime in microseconds
   ```

The values have the same names as the columns above. More about it is described [here](https://github.com/transforming-variability-artifacts/TraVarT/blob/main/docs/Measurement.md#in-a-java-program).

### Step by Step: Optimize a Model
[Optimize](java/src/main/java/at/jku/cps/travart/example/Optimize.java) does the same as `./optimize.sh` for one model, see [Optimize a Model](#optimize-a-model).

1. **Dependency:** the program needs `travart-optimizer`, in addition to `travart-core`.
2. **Transform** `models/car.dsl` to UVL, as in the other programs.
3. **Optimize** the UVL model. This changes the model itself:

   ```java
   DefaultCoreModelOptimizer.getInstance().optimize(car, IModelOptimizer.STRATEGY.CONSTRAINT);
   ```

The program prints the constraints before and after:

```
Before: [Electric => !(Petrol), Petrol => !(Electric), Towbar => Petrol]
After:  [Towbar => Petrol]
```

After this step, you can also transform the smaller model to another language.

### Choose the Languages with Parameters
The program [Transform](java-parameters/src/main/java/at/jku/cps/travart/example/Transform.java) in the folder `java-parameters` works with all languages. It has two parameters, the source and the target:

```
cd java-parameters
mvn -q compile exec:java -Dexec.args="../models/car.Kconfig ../results/car.csv"
```

The languages follow from the names of the files, here Kconfig and DOPLER. You can also **name the languages explicitly**. This is necessary when a file has another extension, here `car.txt`:

```
mvn -q compile exec:java -Dexec.args="../models/car.Kconfig ../results/car.txt --from Kconfig --to DOPLER"
```

|Option|Meaning|
|------|-------|
|`--from`|Language of the source: `UVL`, `Kconfig`, `FeatureIDE`, `DOPLER` or `PPR-DSL`|
|`--to`|Language of the target|
|`--strategy`|`ONE_WAY` (default) or `ROUNDTRIP`|
|`--help`|Shows all parameters|

An option is stronger than the name of the file: with `--from UVL`, the file `car.csv` is read as UVL.

**How it works:** every language has its own class for its models, e.g., `KconfigModel` or `Dopler`. When the languages are chosen while the program runs, the code cannot name these classes. The program solves this in three steps:

1. **One interface for all languages:** [Language](java-parameters/src/main/java/at/jku/cps/travart/example/Language.java) only has the methods `read` (file to UVL model) and `write` (UVL model to file). [PluginLanguage](java-parameters/src/main/java/at/jku/cps/travart/example/PluginLanguage.java) implements it for every plugin, and [UvlLanguage](java-parameters/src/main/java/at/jku/cps/travart/example/UvlLanguage.java) for UVL. The class of the model is only used inside of `PluginLanguage`.
2. **Find the languages:** `Language.byName("Kconfig")` is used for `--from` and `--to`, and `Language.byFile(file)` for the extension of a file.
3. **Transform:** then two lines are enough for all combinations of languages:

   ```java
   FeatureModel uvl = sourceLanguage.read(source, strategy);
   targetLanguage.write(uvl, target, strategy);
   ```

**Limit:** a Kconfig file can include other files with `source`. They are only read when the file is called `Kconfig` or ends with `.Kconfig`. Otherwise, they are left out with a warning.

### Your Own Project
Copy the folder that fits better, with the file `log4j2.xml`, so that you see the warnings. The `pom.xml` contains everything that you need:

|Entry|What it is for|
|-----|--------------|
|`travart-core`|The core with UVL|
|`travart-measurement`|Measures transformations, only in `java`. Leave it out if you do not measure|
|`travart-optimizer`|Makes UVL models smaller, only in `java`. Leave it out if you do not optimize|
|`pf4j`|The plugins implement an interface of this library|
|`TraVarT-kconfig`, `TraVarT-featureide`, `dopler-decision`, `ppr-dsl-plugin`|One entry for each plugin. Leave out the ones that you do not use|
|`repositories`|Only needed for the FeatureIDE plugin and the PPR-DSL plugin, because their libraries are not on Maven Central|
|Property `repositories`|The folder with the clone of the FeatureIDE plugin. Change it if your project is in another place|
|`picocli`|Reads the parameters, only in `java-parameters`|

## Folders

|Folder|Content|
|------|-------|
|`models`|The car in all five languages|
|`expected`|The results of all transformations, one folder for each strategy, and the optimized UVL models in `optimized`. `car.csv.xml` was transformed from `car.csv` to FeatureIDE|
|`my-models`|Your own models|
|`java`|Six Java programs with fixed languages|
|`java-parameters`|A Java program that gets the languages as parameters|
|`results`|The results of `transform.sh`, `measure.sh`, `optimize.sh` and the Java programs|
|`target/travart`|TraVarT, created by `setup.sh`: the command line, the core and their libraries in `lib`, the plugins in `plugins`|

## Contributors

Information about the contributors can be found [here](CONTRIBUTORS.md).

## Licence

The example is licensed under the [Mozilla Public License 2.0](LICENSE), like TraVarT.

## Publications
Start with the first one. If you use TraVarT in your work, please cite it.

1. **The approach:** K. Feichtinger, J. Stöbich, D. Romano, R. Rabiser: [TRAVART: An Approach for Transforming Variability Models](https://doi.org/10.1145/3442391.3442400), VaMoS 2021
2. **What can get lost in a roundtrip:** K. Feichtinger, C. Sundermann, T. Thüm, R. Rabiser: [It's Your Loss: Classifying Information Loss During Variability Model Roundtrip Transformations](https://doi.org/10.1145/3546932.3546990), SPLC 2022
3. **The language in the middle:** D. Benavides, C. Sundermann, K. Feichtinger, J. A. Galindo, R. Rabiser, T. Thüm: [UVL: Feature Modelling with the Universal Variability Language](https://doi.org/10.1016/j.jss.2024.112326), Journal of Systems and Software, 2025
4. **When transformations are useful, and what they need:** K. Feichtinger, R. Rabiser: [Towards Transforming Variability Models: Usage Scenarios, Required Capabilities and Challenges](https://doi.org/10.1145/3382026.3425768), SPLC 2020
5. **The first idea:** K. Feichtinger, R. Rabiser: [Variability Model Transformations: Towards Unifying Variability Modeling](https://doi.org/10.1109/SEAA51224.2020.00037), SEAA 2020
