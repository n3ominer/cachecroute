#!/usr/bin/env bash
# Navigation rapide entre les branches/tags du cours.
#
# Usage :
#   tools/goto.sh starter  <feature>   # ex. starter splash-onboarding  -> feature/splash-onboarding
#   tools/goto.sh solution <feature>   # ex. solution auth              -> solution/auth
#   tools/goto.sh <tag>                # ex. auth-step-03               -> checkout du tag
#
# Features : splash-onboarding | auth | maison
set -euo pipefail
cd "$(dirname "$0")/.."

usage() { grep '^#' "$0" | sed 's/^# \{0,1\}//'; exit 1; }
[ $# -ge 1 ] || usage

# Si l'arbre est sale, on propose de ranger les modifications (git stash).
if [ -n "$(git status --porcelain)" ]; then
  echo "L'arbre de travail est SALE."
  read -r -p "Ranger les modifications avec 'git stash' avant de changer de branche ? [o/N] " ans
  case "$ans" in
    o|O|y|Y) git stash push -u -m "goto.sh $(date +%H:%M:%S)";;
    *) echo "Abandon : committez ou rangez vos modifications d'abord."; exit 1;;
  esac
fi

target=""
case "$1" in
  starter)  [ $# -eq 2 ] || usage; target="feature/$2";;
  solution) [ $# -eq 2 ] || usage; target="solution/$2";;
  *)        target="$1";;   # considéré comme un tag ou un nom de branche
esac

echo "Basculer vers : $target"
git checkout "$target"
echo "OK. Branche/tag : $(git describe --all --always)"
