#!/usr/bin/env bash
# Transforms the car between all languages, with both strategies, and compares the results
# with the folder "expected". "./check.sh --update" stores the results as the expected ones.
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

for strategy in ONE_WAY ROUNDTRIP; do
	for model in models/car.*; do
		for target in UVL:uvl Kconfig:Kconfig FeatureIDE:xml DOPLER:csv PPR-DSL:dsl; do
			language="${target%%:*}"
			extension="${target##*:}"
			[ "$model" = "models/car.$extension" ] && continue
			result="$strategy/$(basename "$model").$extension"
			TRAVART_RESULTS="$results/$strategy" ./transform.sh "$model" "$language" --strategy "$strategy" > /dev/null
			if [ "${1:-}" = "--update" ]; then
				mkdir -p "expected/$strategy"
				cp "$results/$result" "expected/$result"
			fi
			if diff -u "expected/$result" "$results/$result"; then
				right=$((right + 1))
				echo "OK     $result"
			else
				wrong=$((wrong + 1))
				echo "WRONG  $result"
			fi
		done
	done
done

echo "$right of $((right + wrong)) transformations give the expected result."
[ "$wrong" -eq 0 ]
