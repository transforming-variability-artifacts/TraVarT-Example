#!/usr/bin/env bash
# Transforms the car between all languages, with both strategies, optimizes the UVL models that
# were transformed with ONE_WAY, and compares the results with the folder "expected". "./check.sh --update" stores the results as the expected ones.
set -uo pipefail

cd "$(dirname "$0")" || exit 1
if [ ! -d target/travart/plugins ]; then
	echo "TraVarT is not built yet. Please run ./setup.sh first." >&2
	exit 1
fi

results="target/check"
rm -rf "$results"
right=0
wrong=0
update="${1:-}"

# Compares one result with the expected one
compare() {
	if [ "$update" = "--update" ]; then
		mkdir -p "$(dirname "expected/$1")"
		cp "$results/$1" "expected/$1"
	fi
	if diff -u "expected/$1" "$results/$1"; then
		right=$((right + 1))
		echo "OK     $1"
	else
		wrong=$((wrong + 1))
		echo "WRONG  $1"
	fi
}

for strategy in ONE_WAY ROUNDTRIP; do
	for model in models/car.*; do
		for target in UVL:uvl Kconfig:Kconfig FeatureIDE:xml DOPLER:csv PPR-DSL:dsl; do
			language="${target%%:*}"
			extension="${target##*:}"
			[ "$model" = "models/car.$extension" ] && continue
			TRAVART_RESULTS="$results/$strategy" ./transform.sh "$model" "$language" --strategy "$strategy" > /dev/null
			compare "$strategy/$(basename "$model").$extension"
		done
	done
done

transformations="$right of $((right + wrong)) transformations"

right=0
wrong=0
mkdir -p "$results/uvl"
cp "$results"/ONE_WAY/*.uvl "$results/uvl"
TRAVART_RESULTS="$results" ./optimize.sh "$results/uvl" > /dev/null
for model in "$results"/uvl/*.uvl; do
	compare "optimized/$(basename "$model")"
done
echo "$transformations and $right of $((right + wrong)) optimized models are as expected."
[ "$wrong" -eq 0 ]
