#!/usr/bin/env bash
# Measures the transformation of a model, or of all models in a folder, to another language.
set -euo pipefail

folder="$(cd "$(dirname "$0")" && pwd)"

if [ $# -lt 3 ]; then
	echo "Usage:    ./benchmark.sh <model or folder> <from> <to> [options of TraVarT]" >&2
	echo "          <from> and <to> are UVL, Kconfig, FeatureIDE or DOPLER" >&2
	echo "Example:  ./benchmark.sh models UVL Kconfig" >&2
	exit 1
fi

models="$1"
source="$2"
target="$3"
shift 3

results="${TRAVART_RESULTS:-$folder/results}"
mkdir -p "$results"
times="$results/times-$source-$target.csv"
# TraVarT adds its results to an existing file and skips the models that are already in it
rm -f "$times"

"$folder/travart.sh" benchmark "$models" "$results" --source-type "$source" --target-type "$target" \
	--write-benchmarks "$times" --no-serialize "$@"

echo "Written: $times"
