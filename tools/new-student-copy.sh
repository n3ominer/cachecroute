#!/usr/bin/env bash
# (Facultatif) Exporte le SOCLE (main) sans l'historique Git ni les branches de correction,
# pour distribuer le code de départ aux étudiants sans leur donner les solutions.
#
# Usage : tools/new-student-copy.sh [dossier-de-sortie]
set -euo pipefail
cd "$(dirname "$0")/.."

out="${1:-../cachecroute-etudiants}"
echo "Export de 'main' (sans historique) vers : $out"
rm -rf "$out"
mkdir -p "$out"
git archive main | tar -x -C "$out"
echo "Fait. Ce dossier ne contient pas le .git ni les branches solution/*."
echo "Astuce : les étudiants peuvent y faire 'git init' pour repartir proprement."
