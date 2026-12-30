#!/usr/bin/env bash
# Transforms one model to another language and writes the result to the folder "results".
set -euo pipefail

folder="$(cd "$(dirname "$0")" && pwd)"

if [ $# -lt 2 ]; then
	echo "Usage:    ./transform.sh <model> <UVL|Kconfig|FeatureIDE|DOPLER|PPR-DSL> [options of TraVarT]" >&2
	echo "Example:  ./transform.sh models/car.uvl Kconfig --strategy ROUNDTRIP" >&2
	exit 1
fi

model="$1"
target="$2"
shift 2

# The language of the model follows from its name
case "$model" in
	*.uvl) source="UVL" ;;
	*Kconfig) source="Kconfig" ;;
	*.xml) source="FeatureIDE" ;;
	*.csv) source="DOPLER" ;;
	*.dsl) source="PPR-DSL" ;;
	*) echo "Unknown file type: $model (known: .uvl, Kconfig, .xml, .csv, .dsl)" >&2; exit 1 ;;
esac

results="${TRAVART_RESULTS:-$folder/results}"
mkdir -p "$results"
marker="$(mktemp)"
trap 'rm -f "$marker"' EXIT

"$folder/travart.sh" transform "$model" "$results" --source-type "$source" --target-type "$target" --strict "$@"

find "$results" -type f -newer "$marker" | sed 's/^/Written: /'
