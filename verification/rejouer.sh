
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

JAR="$ROOT/target/taskflow-1.2.0.jar"

if ! command -v java >/dev/null 2>&1; then
  echo "ERREUR : Java doit etre installe et accessible dans PATH."
  exit 1
fi

# Compiler et generer le JAR autonome
if [ "${TASKFLOW_JAR_PREBUILT:-0}" != "1" ]; then
  if ! (cd "$ROOT" && ./mvnw -B -ntp clean package); then
    echo "ECHEC : compilation Maven impossible."
    exit 1
  fi
fi

if [ ! -f "$JAR" ]; then
  echo "ERREUR : JAR introuvable : $JAR"
  exit 1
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
    echo "[ABSENTE] Reference manquante : $name"
    failed=1
    continue
  fi

  sed $'s/\r$//' "$scenario" > "$TMP/scenario.txt"
  scenario="$TMP/scenario.txt"

  if grep -q '^### RESTART ###$' "$scenario"; then
    sed '/^### RESTART ###$/,$d' "$scenario" > "$TMP/part1.txt"
    sed '1,/^### RESTART ###$/d' "$scenario" > "$TMP/part2.txt"

    if ! (cd "$work" && java -Dfile.encoding=UTF-8 -jar "$JAR" < "$TMP/part1.txt") > "$TMP/out1.txt"; then
      echo "[ECHEC] Avant redemarrage : $name"
      failed=1
      continue
    fi

    if ! (cd "$work" && java -Dfile.encoding=UTF-8 -jar "$JAR" < "$TMP/part2.txt") > "$TMP/out2.txt"; then
      echo "[ECHEC] Apres redemarrage : $name"
      failed=1
      continue
    fi

    cat "$TMP/out1.txt" "$TMP/out2.txt" > "$actual"
  else
    if ! (cd "$work" && java -Dfile.encoding=UTF-8 -jar "$JAR" < "$scenario") > "$actual"; then
      echo "[ECHEC] Execution interrompue : $name"
      failed=1
      continue
    fi
  fi

  count=$((count + 1))

  sed $'s/\r$//' "$reference" > "$TMP/reference-normalisee.txt"
  sed $'s/\r$//' "$actual" > "$TMP/actual-normalise.txt"

  if diff -u "$TMP/reference-normalisee.txt" "$TMP/actual-normalise.txt"; then
    echo "[REUSSI] $name"
  else
    echo "[ECHEC] $name - difference detectee"
    failed=1
  fi
done

echo
echo "$count scenario(s) execute(s)."

if [ "$count" -eq 0 ]; then
  echo "ERREUR : aucun scenario execute."
  exit 1
fi

if [ "$failed" -eq 0 ]; then
  echo "Tous les scenarios correspondent aux references."
else
  echo "Au moins un scenario differe des references."
  exit 1
fi
