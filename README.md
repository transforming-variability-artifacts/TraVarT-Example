# TraVarT Example

This repository shows how to use [TraVarT](https://github.com/transforming-variability-artifacts/TraVarT) on the command line, with the plugins for [Kconfig](https://github.com/transforming-variability-artifacts/TraVarT-Kconfig-Language), [FeatureIDE](https://github.com/transforming-variability-artifacts/TraVarT-FeatureIDEPlugin) and [DOPLER](https://github.com/transforming-variability-artifacts/TraVarT-DOPLERPlugin).
It contains the same car in all four languages, and scripts to transform it.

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

   `TraVarT-DOPLER-Analysis` is the library of the DOPLER plugin. If the repositories are in another folder than this one, write it into the variable `TRAVART_REPOSITORIES`.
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

UVL is in the middle of every transformation: from Kconfig to DOPLER, TraVarT first creates a UVL model.

All other arguments are options of TraVarT, for example:

|Option|Meaning|
|------|-------|
|`--strategy ROUNDTRIP`|The result can be transformed back. Without it, the result is meant to be used on its own in the target language (`ONE_WAY`)|
|`--timeout 60`|Stop after 60 seconds instead of 5, for large models|
|`-v`|Show what happens|

Warnings name everything that the target language cannot express.

**There and back:**

```
./transform.sh models/car.uvl Kconfig --strategy ROUNDTRIP
./transform.sh results/car.uvl.Kconfig UVL --strategy ROUNDTRIP
```

**Your own models:** put them into the folder `my-models`. Git ignores its content.

**All commands of TraVarT:** use `./travart.sh`, e.g., `./travart.sh plugin` for the list of plugins or `./travart.sh help transform` for all options.

## The Car
The car has a petrol or an electric engine, and optionally a radio with Bluetooth, USB or both. Only a car with a petrol engine can have a towbar.
These are 12 different cars, in all four models and in all results.

## Folders

|Folder|Content|
|------|-------|
|`models`|The car in all four languages|
|`expected`|The results of all transformations, one folder for each strategy. `car.csv.xml` was transformed from `car.csv` to FeatureIDE|
|`my-models`|Your own models|
|`results`|The results of `transform.sh`|
|`target/travart`|TraVarT, created by `setup.sh`: core and its libraries in `lib`, the plugins in `plugins`|

When a transformation was changed on purpose, `./check.sh --update` stores the new results in `expected`. Look at the differences before you commit them.
