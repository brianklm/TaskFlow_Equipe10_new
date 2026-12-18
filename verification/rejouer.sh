#!/usr/bin/env bash
set -uo pipefail

# Configuration isolee des tests de regression
export APP_ENV=test
export TASKFLOW_DONNEES=data/taches.txt
export TASKFLOW_EXPORTS=exports

if [ -z "${RAPPORTS_CLE:-}" ]; then
  echo "ERREUR : RAPPORTS_CLE doit etre fournie."
  exit 1
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SCENARIOS="$ROOT/verification/scenarios"
REFERENCES="$ROOT/verification/references-v1.1.0"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
BUILD="$ROOT/target/classes"

if ! command -v javac >/dev/null 2>&1 || ! command -v java >/dev/null 2>&1; then
  echo "ERREUR : Java (JDK) doit être installé et accessible dans PATH."
  exit 1
fi

if ! (cd "$ROOT" && ./mvnw -B -ntp clean package org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath -DincludeScope=runtime -Dmdep.outputFile=target/classpath.txt); then
  echo "ÉCHEC : compilation impossible."
  exit 1
fi

# Construire le classpath avec les dependances Maven.
CLASSPATH="$BUILD"
CLASSPATH_FILE="$ROOT/target/classpath.txt"

if [ ! -f "$CLASSPATH_FILE" ]; then
  echo "ERREUR : classpath Maven introuvable."
  exit 1
fi

DEPENDENCIES="$(cat "$CLASSPATH_FILE")"

if [ -n "$DEPENDENCIES" ]; then
  CLASSPATH="$BUILD:$DEPENDENCIES"
fi

failed=0
count=0
for scenario in "$SCENARIOS"/*.txt; do
  [ -e "$scenario" ] || continue
  name="$(basename "$scenario")"
  reference="$REFERENCES/$name"
  actual="$TMP/$name"
  work="$TMP/work-${name%.txt}"
  mkdir -p "$work"

  if [ ! -f "$reference" ]; then
    echo "[ABSENTE] Référence manquante : $name"
    failed=1
    continue
  fi

  # Normaliser aussi les entrées des scénarios
  sed $'s/\r$//' "$scenario" > "$TMP/scenario-normalise.txt"
  scenario="$TMP/scenario-normalise.txt"

  if grep -q '^### RESTART ###$' "$scenario"; then
    sed '/^### RESTART ###$/,$d' "$scenario" > "$TMP/part1.txt"
    sed '1,/^### RESTART ###$/d' "$scenario" > "$TMP/part2.txt"
    if ! (cd "$work" && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp "$CLASSPATH" taskflow.Main < "$TMP/part1.txt") > "$TMP/out1.txt"; then
      echo "[ÉCHEC] Exécution interrompue : $name (avant redémarrage)"; failed=1; continue
    fi
    if ! (cd "$work" && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp "$CLASSPATH" taskflow.Main < "$TMP/part2.txt") > "$TMP/out2.txt"; then
      echo "[ÉCHEC] Exécution interrompue : $name (après redémarrage)"; failed=1; continue
    fi
    cat "$TMP/out1.txt" "$TMP/out2.txt" > "$actual"
  else
    if ! (cd "$work" && java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -cp "$CLASSPATH" taskflow.Main < "$scenario") > "$actual"; then
      echo "[ÉCHEC] Exécution interrompue : $name"; failed=1; continue
    fi
  fi

  count=$((count + 1))
  # Normalisation des fins de ligne CRLF vers LF
  sed $'s/\r$//' "$reference" > "$TMP/reference-normalisee.txt"
  sed $'s/\r$//' "$actual" > "$TMP/actual-normalise.txt"

  if diff -u "$TMP/reference-normalisee.txt" "$TMP/actual-normalise.txt"; then
    echo "[RÉUSSI] $name"
  else
    echo "[ÉCHEC] $name — différence détectée"
    failed=1
  fi
done

echo
echo "$count scénario(s) exécuté(s)."
if [ "$count" -eq 0 ]; then
  echo "ERREUR : aucun scénario exécuté."
  exit 1
fi

if [ "$failed" -eq 0 ]; then
  echo "Tous les scénarios correspondent aux références."
else
  echo "Au moins un scénario diffère des références."
  exit 1
fi
