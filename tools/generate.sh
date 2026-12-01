#!/usr/bin/env sh
# Rigenera dalla specifica (spec/scanner.json) enum, richieste e modelli tipizzati e docs/ricerche.md.
#   tools/generate.sh           scrive i file
#   tools/generate.sh --check   esce con 1 se non sono aggiornati
#   tools/generate.sh --pull    scarica prima l'ultima specifica da docs.dokicasa.it
# Il generatore (src/test/java/.../codegen/Generator.java) gira come file sorgente singolo:
# non serve che l'SDK compili, serve solo Jackson.
set -e
cd "$(dirname "$0")/.."
if [ "$1" = "--pull" ]; then
  curl -fsSL https://docs.dokicasa.it/sdk/spec/scanner.json -o spec/scanner.json
  echo "spec/scanner.json aggiornato"
  shift
fi
CP_FILE=target/generator.classpath
mkdir -p target
./mvnw -q dependency:build-classpath -Dmdep.outputFile="$CP_FILE" -Dmdep.includeArtifactIds=jackson-databind,jackson-core,jackson-annotations >/dev/null
java -cp "$(cat "$CP_FILE")" src/test/java/it/dokicasa/sdk/codegen/Generator.java "$@"
