# Séance 2 — Section « Maison »

**Branche de départ** : `feature/maison` (part de `solution/auth`).
**But** : créer une maison (code à 4 chiffres), la partager, rejoindre une maison au pavé numérique.

> Tests « À compléter » rouges au départ. En retard ? `tools/goto.sh solution maison` ou un tag
> `maison-step-0x`.

---

## Partie A — Domaine + écran de choix

### S2-01 · Domaine Maison
- **Notion** : modèle `House`, interface `HouseRepository`, implémentation `InMemory`,
  générateur de code **pur et injectable** (graine pour les tests).
- **À faire** : `createHouse(name)`, `joinHouse(code)`, `enter(code)`, `currentHouse(): Flow<House?>` ;
  maison pré-remplie « Coloc des Lilas » / **4827** ; code à 4 chiffres **sans doublon**.
  Attention : `createHouse` fabrique la maison mais ne la rend PAS courante — sinon l'écran de
  succès (S2-04) serait court-circuité. C'est `enter(code)` qui l'active.
- **Réussite** : `HouseCodeGeneratorTest` et `HouseRepositoryTest` passent au vert.

### S2-02 · Écran de choix
- **À faire** : deux cartes héros 232 dp — « Créer » (`primaryContainer`, `obj_maison`) et
  « Rejoindre » (`secondaryContainer`, `obj_porte`), pastille chevron 48 dp, toute la carte
  cliquable (`Role.Button`).
- **Réussite** : `@Preview` clair + sombre conformes ; les deux cartes naviguent.

---

## Partie B — Création + succès

### S2-03 · Créer une maison
- **À faire** : `CcTextField` « Nom de la maison » (focus auto, compteur « n / 30 »), CTA désactivé
  tant que vide, `imePadding`.
- **Réussite** : saisie → activation du bouton ; création → écran de succès.

### S2-04 · Maison créée (code)
- **Notion** : presse-papiers (`LocalClipboardManager`), partage (`Intent.ACTION_SEND`), snackbar.
- **À faire** : `ill_success`, 4 tuiles de code (64 × 80, chiffre serif), « Copier » (snackbar
  « Code copié ») et « Partager », CTA « Accéder au stock ».
- **Réussite** : « Copier » met le code dans le presse-papiers + snackbar.

---

## Partie C — Rejoindre (pavé numérique maison)

### S2-05 · `PinRow` + `NumericKeypad` + `JoinHouseViewModel`
- **Notion** : état d'un code à 4 chiffres, `errorShake`, **jamais** le clavier système.
- **À faire** : ajouter un chiffre (max 4), supprimer, valider via `HouseRepository.joinHouse` ;
  état invalide (tuiles `Error` + secousse + message) ; le 1ᵉʳ chiffre tapé efface l'erreur.
- **Réussite** : `JoinHouseViewModelTest` passe au vert ; 4 états visuels (vide/partiel/complet/invalide).

---

## Partie D — Garde de navigation + finitions

### S2-06 · `StartDestination` complet
- **À faire** : onboarding non vu → onboarding ; non connecté → auth ; connecté **sans maison** →
  Maison ; avec maison → accueil. Un seul endroit, **tableau de vérité commenté**.
- **À faire** : l'accueil affiche le nom de la maison et son code.
- **Réussite** : `RootViewModelTest` passe au vert ; passe d'accessibilité à 200 % OK sur
  Connexion, Inscription, Choix, Rejoindre.

---

## Critères de réussite de la séance
`./gradlew testDebugUnitTest` **tout vert** ; parcours choix → créer → code, et choix → rejoindre
(code **4827**) → accueil.
