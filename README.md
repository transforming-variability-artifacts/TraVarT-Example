# TraVarT Example

This repository shows how to transform variability models with [TraVarT](https://github.com/transforming-variability-artifacts/TraVarT), on the command line and in Java.
It contains the same car in four languages, scripts and Java programs to transform it into each other language, and the expected results.

- [What is TraVarT?](#what-is-travart)
- [The Repositories](#the-repositories)
- [Getting Started](#getting-started)
- [Transform a Model](#transform-a-model)
- [What Happens in a Transformation](#what-happens-in-a-transformation)
- [The Car](#the-car)
- [One Way or Round Trip](#one-way-or-round-trip)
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
```

## The Repositories
TraVarT has a core, and a plugin for every language except UVL:

|Repository|What it does|
|----------|------------|
|[TraVarT](https://github.com/transforming-variability-artifacts/TraVarT)|The core: reads and writes UVL, finds the plugins, and contains the command line|
|[TraVarT-Kconfig-Language](https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language)|Plugin for [Kconfig](https://docs.kernel.org/kbuild/kconfig-language.html), the language that configures the Linux kernel|
|[TraVarT-FeatureIDEPlugin](https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin)|Plugin for the feature models of [FeatureIDE](https://featureide.github.io/), a tool for product lines in Eclipse|
|[TraVarT-DOPLERPlugin](https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin)|Plugin for DOPLER decision models. They describe a product line as questions to the user|
|[TraVarT-DOPLER-Analysis](https://github.com/transforming-variability-artifacts/TraVarT-DOPLER-Analysis)|Library that the DOPLER plugin uses to read and write its models. On its own, it analyzes decision models with solvers|

More models to try: [DOPLER-models](https://github.com/transforming-variability-artifacts/DOPLER-models).

## Getting Started
You need Git, Maven and JDK 21 or newer. The scripts run on macOS and Linux.

1. Clone these repositories into the same folder:

   ```
   git clone https://github.com/transforming-variability-artifacts/TraVarT.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-DOPLER-Analysis.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin.git
   git clone https://github.com/transforming-variability-artifacts/TraVarT-Example.git
   ```

   If the repositories are in another folder than this one, write it into the variable `TRAVART_REPOSITORIES`.
2. Build everything: `./setup.sh`. Run it again after every change in one of the repositories.
3. Check that it works: `./check.sh`. The last line has to be `24 of 24 transformations give the expected result.`

## Transform a Model

```
./transform.sh models/car.uvl Kconfig
```

The result is `results/car.uvl.Kconfig`. The second argument is the target language: `UVL`, `Kconfig`, `FeatureIDE` or `DOPLER`. The source language follows from the name of the file:

|Language|File|Example|
|--------|----|-------|
|UVL|`.uvl`|[car.uvl](models/car.uvl)|
|Kconfig|`Kconfig` or `.Kconfig`|[car.Kconfig](models/car.Kconfig)|
|FeatureIDE|`.xml`|[car.xml](models/car.xml)|
|DOPLER|`.csv`|[car.csv](models/car.csv)|

All other arguments are options of TraVarT, for example:

|Option|Meaning|
|------|-------|
|`--strategy ROUNDTRIP`|The result can be transformed back, see [One Way or Round Trip](#one-way-or-round-trip)|
|`--timeout 60`|Stop after 60 seconds instead of 5, for large models|
|`-v`|Show what happens|

**Your own models:** put them into the folder `my-models`. Git ignores its content.

**All commands of TraVarT:** use `./travart.sh`, e.g., `./travart.sh plugin` for the list of plugins or `./travart.sh help transform` for all options.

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

## The Car
The car has a petrol or an electric engine, and optionally a radio with Bluetooth, USB or both. Only a car with a petrol engine can have a towbar.
These are 12 different cars, in all four models and in all results.

Each language describes this in its own way:

|Part of the car|[UVL](models/car.uvl)|[Kconfig](models/car.Kconfig)|[FeatureIDE](models/car.xml)|[DOPLER](models/car.csv)|
|---|---|---|---|---|
|Petrol or electric|`alternative` group|`choice`|`<alt>`|`Enumeration` with the cardinality `1:1`|
|Radio is optional|`optional` group|`bool`|`<feature>` or group without `mandatory="true"`|`Boolean`|
|Bluetooth, USB or both|`or` group|two `bool`, USB is switched on without Bluetooth|`<or>`|`Enumeration` with the cardinality `1:2`|
|Towbar only with petrol|`Towbar => Petrol`|`depends on Petrol`|`<imp>` with `Towbar` and `Petrol`|`if (Towbar) {Engine = Petrol;}`|

The or group shows why the structure can change: Kconfig has no such group. Therefore, the plugin writes two single options and a condition that allows the same cars.

## One Way or Round Trip
There are two strategies:

|Strategy|Result|Use it to|
|--------|------|---------|
|`ONE_WAY` (default)|Can be used on its own in the target language. It is not intended to be transformed back|switch to another language or tool|
|`ROUNDTRIP`|Contains additional information, so that it can be transformed back|work on a model in another language for a while, and then return|

The additional information looks different in each language: in Kconfig, there are comments such as `# travart: or Radio`, and in DOPLER, there are additional decisions such as `Car#`. Compare [ONE_WAY/car.uvl.csv](expected/ONE_WAY/car.uvl.csv) and [ROUNDTRIP/car.uvl.csv](expected/ROUNDTRIP/car.uvl.csv).
With both strategies, the allowed products stay the same.

There and back:

```
./transform.sh models/car.uvl Kconfig --strategy ROUNDTRIP
./transform.sh results/car.uvl.Kconfig UVL --strategy ROUNDTRIP
```

The second result is `results/car.uvl.Kconfig.uvl`. It has the same features and groups as `models/car.uvl`, and one more constraint. This constraint only repeats the or group, so it does not change the allowed cars.

## What the Scripts Do

|Script|What it does|
|------|------------|
|`setup.sh`|Builds the core, the DOPLER library and the plugins with Maven, without their tests. Then it puts everything together in `target/travart`|
|`transform.sh`|Transforms one model. It finds the source language from the file name and writes the result to `results`|
|`check.sh`|Transforms the car from every language to all others with both strategies (24 transformations), and compares the results with `expected`|
|`travart.sh`|Runs the command line of TraVarT with all plugins|

When a transformation was changed on purpose, `./check.sh --update` stores the new results in `expected`. Look at the differences before you commit them.

## Use TraVarT in Java
In a Java program, you can also look at the model between two steps, change it, or use TraVarT as a part of your own tool. The folder [java](java) is a small Maven project with three programs:

|Program|What it shows|Result|
|-------|-------------|------|
|[TransformFile](java/src/main/java/at/jku/cps/travart/example/TransformFile.java)|The four steps of a transformation: Kconfig to DOPLER|`results/car.Kconfig.csv`|
|[ChangeModel](java/src/main/java/at/jku/cps/travart/example/ChangeModel.java)|Change a model before it is written in another language: the car gets a sport mode, which needs the petrol engine. UVL to FeatureIDE|`results/sportscar.xml`|
|[ThereAndBack](java/src/main/java/at/jku/cps/travart/example/ThereAndBack.java)|A round trip: UVL to Kconfig to UVL|`results/car.uvl.Kconfig` and `results/car.uvl.Kconfig.uvl`|

Run `./setup.sh` first, because it installs the core and the plugins in your local Maven repository. Then go to the folder `java` and start a program:

```
cd java
mvn -q compile exec:java -Dexec.mainClass=at.jku.cps.travart.example.TransformFile
```

In an IDE, open the folder `java` as a Maven project, and use this folder as the working directory.

`mvn verify` runs the tests. They run the three programs, and all 24 transformations in Java. The results have to be the same as on the command line.

**For your own project:** copy the folder `java`. Its [pom.xml](java/pom.xml) contains everything that you need: the core, `pf4j`, and one dependency for each plugin. You can leave out the plugins that you do not use. The plugin for FeatureIDE also needs the entry in `repositories`, because its library is not on Maven Central. If the repositories are in another folder, change the property `repositories`.

## Folders

|Folder|Content|
|------|-------|
|`models`|The car in all four languages|
|`expected`|The results of all transformations, one folder for each strategy. `car.csv.xml` was transformed from `car.csv` to FeatureIDE|
|`my-models`|Your own models|
|`java`|The Java programs, an own Maven project|
|`results`|The results of `transform.sh` and of the Java programs|
|`target/travart`|TraVarT, created by `setup.sh`: core and its libraries in `lib`, the plugins in `plugins`|

## Publications
Start with the first one. If you use TraVarT in your work, please cite it.

1. **The approach:** K. Feichtinger, J. Stöbich, D. Romano, R. Rabiser: [TRAVART: An Approach for Transforming Variability Models](https://doi.org/10.1145/3442391.3442400), VaMoS 2021
2. **What can get lost in a round trip:** K. Feichtinger, C. Sundermann, T. Thüm, R. Rabiser: [It's Your Loss: Classifying Information Loss During Variability Model Roundtrip Transformations](https://doi.org/10.1145/3546932.3546990), SPLC 2022
3. **The language in the middle:** D. Benavides, C. Sundermann, K. Feichtinger, J. A. Galindo, R. Rabiser, T. Thüm: [UVL: Feature Modelling with the Universal Variability Language](https://doi.org/10.1016/j.jss.2024.112326), Journal of Systems and Software, 2025
4. **When transformations are useful, and what they need:** K. Feichtinger, R. Rabiser: [Towards Transforming Variability Models: Usage Scenarios, Required Capabilities and Challenges](https://doi.org/10.1145/3382026.3425768), SPLC 2020
5. **The first idea:** K. Feichtinger, R. Rabiser: [Variability Model Transformations: Towards Unifying Variability Modeling](https://doi.org/10.1109/SEAA51224.2020.00037), SEAA 2020
