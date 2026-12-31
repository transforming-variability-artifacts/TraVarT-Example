#!/usr/bin/env bash
# Makes a UVL model, or all UVL models in a folder, smaller. The allowed products stay the same.
set -euo pipefail

folder="$(cd "$(dirname "$0")" && pwd)"

if [ $# -lt 1 ]; then
	echo "Usage:    ./optimize.sh <UVL model or folder> [options of TraVarT]" >&2
	echo "Example:  ./optimize.sh results/car.dsl.uvl --strategy CONSTRAINT" >&2
	exit 1
fi

model="$1"
shift

results="${TRAVART_RESULTS:-$folder/results}/optimized"
"$folder/travart.sh" optimize "$model" "$results" "$@"
echo "Written to: $results"
