#!/usr/bin/env bash
# Builds core and the command line, the library of the DOPLER plugin and the plugins, and puts them together in target/travart.
# The repositories have to be next to this one, or in the folder TRAVART_REPOSITORIES.
set -euo pipefail

folder="$(cd "$(dirname "$0")" && pwd)"
repositories="$(cd "${TRAVART_REPOSITORIES:-$folder/..}" && pwd)"
organization="https://github.com/transforming-variability-artifacts"
projects="TraVarT TraVarT-Kconfig-Language TraVarT-FeatureIDEPlugin TraVarT-DOPLER-Analysis TraVarT-DOPLERPlugin TraVarT-PPR-DSLPlugin"

command -v mvn > /dev/null || { echo "Please install Maven first." >&2; exit 1; }

for project in $projects; do
	if [ ! -f "$repositories/$project/pom.xml" ]; then
		echo "$project is missing in $repositories. Get it with:" >&2
		echo "  git clone $organization/$project.git \"$repositories/$project\"" >&2
		exit 1
	fi
done

# Tests are skipped, run "mvn verify" in a repository for them.
# The other two options are for TraVarT-DOPLER-Analysis: no check of the code format, no download of the solvers.
options="-DskipTests -Dspotless.check.skip=true -DskipHostNatives=true"
for project in $projects; do
	echo "Building $project ..."
	mvn -q -f "$repositories/$project/pom.xml" clean install $options
done

echo "Putting everything together ..."
mvn -q -f "$folder/pom.xml" clean package -Drepositories="$repositories"
echo "Done. Next step: ./check.sh"
