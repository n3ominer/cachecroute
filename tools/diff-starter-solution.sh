#!/usr/bin/env bash
# Montre ce que le prof va coder en live : la différence entre le STARTER et la SOLUTION
# d'une feature. D'abord un résumé (--stat), puis le diff détaillé.
#
# Usage : tools/diff-starter-solution.sh <feature>
#   feature : splash-onboarding | auth | maison
set -euo pipefail
cd "$(dirname "$0")/.."

[ $# -eq 1 ] || { echo "Usage : $0 <splash-onboarding|auth|maison>"; exit 1; }
f="$1"

echo "===== Résumé (fichiers touchés) : feature/$f  ->  solution/$f ====="
git diff --stat "feature/$f" "solution/$f"
echo
echo "===== Diff détaillé ====="
git diff "feature/$f" "solution/$f"
