#!/usr/bin/env bash
# Vérifie toutes les branches du cours et contrôle l'ATTENTE pédagogique :
#   - un STARTER (feature/*) doit COMPILER et passer LINT, mais ses tests « À compléter »
#     sont ROUGES par conception (sinon il n'y aurait rien à coder en cours) ;
#   - une SOLUTION (solution/*) et le SOCLE (main) doivent être ENTIÈREMENT VERTS.
#
# Le script sort en erreur si une branche ne respecte pas son attente.
# ATTENTION : il change de branche ; l'arbre doit être propre.
set -uo pipefail
cd "$(dirname "$0")/.."

if [ -n "$(git status --porcelain)" ]; then
  echo "Arbre de travail SALE : committez/ragez vos modifications avant check-all." >&2
  exit 1
fi
START_BRANCH="$(git rev-parse --abbrev-ref HEAD)"
GRADLE="./gradlew --no-configuration-cache -q"

# Branches dont les tests doivent être VERTS
GREEN_BRANCHES="main solution/splash-onboarding solution/auth solution/maison"
# Starters : compilent + lint OK, mais tests ROUGES
STARTER_BRANCHES="feature/splash-onboarding feature/auth feature/maison"

status=0
printf "%-32s | %-8s | %-8s | %-10s | %s\n" "BRANCHE" "ASSEMBLE" "LINT" "TESTS" "VERDICT"
printf -- "-%.0s" {1..90}; echo

run() { git checkout -q "$1" 2>/dev/null || { echo "  (branche $1 absente)"; return 2; }; }

check() {
  local branch="$1" expect_tests="$2"   # expect_tests = green|red
  run "$branch" || return
  # On repart d'un build propre : sinon les classes générées (Hilt/KSP) d'une autre branche
  # peuvent polluer la compilation incrémentale après un changement de branche.
  rm -rf app/build
  local a l t verdict="OK"
  $GRADLE assembleDebug >/dev/null 2>&1 && a="PASS" || a="FAIL"
  $GRADLE lintDebug     >/dev/null 2>&1 && l="PASS" || l="FAIL"
  $GRADLE testDebugUnitTest >/dev/null 2>&1 && t="GREEN" || t="RED"

  if [ "$a" != "PASS" ] || [ "$l" != "PASS" ]; then verdict="ÉCHEC (compile/lint)"; status=1; fi
  if [ "$expect_tests" = "green" ] && [ "$t" != "GREEN" ]; then verdict="ÉCHEC (tests devraient être verts)"; status=1; fi
  if [ "$expect_tests" = "red" ]   && [ "$t" != "RED" ];   then verdict="ÉCHEC (tests devraient être rouges)"; status=1; fi

  printf "%-32s | %-8s | %-8s | %-10s | %s\n" "$branch" "$a" "$l" "$t" "$verdict"
}

for b in $GREEN_BRANCHES;   do check "$b" green; done
for b in $STARTER_BRANCHES; do check "$b" red;   done

git checkout -q "$START_BRANCH"
echo
[ $status -eq 0 ] && echo "RÉSULTAT : conforme à l'attente pédagogique." || echo "RÉSULTAT : NON conforme (voir ci-dessus)."
exit $status
