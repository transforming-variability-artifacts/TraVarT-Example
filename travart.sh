#!/usr/bin/env bash
# Runs the command line of TraVarT with all plugins, e.g. "./travart.sh plugin".
set -euo pipefail

folder="$(cd "$(dirname "$0")" && pwd)"
travart="$folder/target/travart"

if [ ! -d "$travart/plugins" ]; then
	echo "TraVarT is not built yet. Please run ./setup.sh first." >&2
	exit 1
fi

# iCloud Drive sometimes creates copies such as "name 2.jar". Then a plugin would be loaded twice.
find "$travart" -name '* *.jar' -delete

exec java -Dpf4j.pluginsDir="$travart/plugins" -cp "$travart/lib/*" \
	at.jku.cps.travart.core.cli.TraVarTCommand "$@"
