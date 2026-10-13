#!/usr/bin/env bash
# Carte des branches et des tags du projet + état de l'arbre de travail.
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== Branche courante =="
git rev-parse --abbrev-ref HEAD
echo

echo "== Branches locales =="
git branch --format='  %(refname:short)'
echo

echo "== Tags de rattrapage =="
git tag --sort=creatordate | sed 's/^/  /'
echo

echo "== État de l'arbre de travail =="
if [ -z "$(git status --porcelain)" ]; then
  echo "  propre (rien à committer)"
else
  echo "  SALE : des modifications ne sont pas committées"
  git status --short | sed 's/^/    /'
fi
