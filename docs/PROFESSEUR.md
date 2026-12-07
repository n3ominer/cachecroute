# Guide du professeur

Support de **deux séances de 3 h**. Live coding + exercices + correction en fin de séance.
Périmètre : Splash/Onboarding, Auth Firebase, section Maison. (Stock/Courses/Chat/Réglages
hors périmètre → écran d'accueil placeholder.)

---

## 0. À vérifier AVANT la séance

- **JDK 17** (`java -version`).
- **Android Studio** récent + **SDK Android**. `compileSdk`/`targetSdk` = **37** (valeur installée
  sur la machine de préparation ; AGP **9.4.1**, Gradle **9.6**, Kotlin **2.2.10**, Compose BOM
  **2026.02.01**). `minSdk` = **26**.
- Un **émulateur** Android démarré (ou un appareil en USB, `adb devices`).
- **Firebase** : soit le vrai `google-services.json` en place, soit l'**émulateur Auth**, soit le
  **mode Fake**. Voir `docs/FIREBASE.md`. **Tester les trois modes la veille.**
- `./gradlew assembleDebug` passe au vert sur `main`.

> Le dépôt distant étant **public**, les branches `solution/*` et les **tags** de rattrapage ne
> sont **pas** poussés (les étudiants verraient la correction). Ils vivent en local sur ta machine.
> Tu peux les pousser si tu rends le dépôt **privé** (voir § Push).

---

## 1. Carte des branches

| Branche | Rôle | Poussée sur origin ? |
|---|---|---|
| `main` | Socle distribué au début de la séance 1 | **oui** |
| `feature/splash-onboarding` | Starter séance 1·A | oui |
| `solution/splash-onboarding` | Correction A | non (dépôt public) |
| `feature/auth` | Starter séance 1·B+C | oui |
| `solution/auth` | Correction fin séance 1 | non |
| `feature/maison` | Starter séance 2 | oui |
| `solution/maison` | Correction fin séance 2 | non |

Chaînage : `feature/auth` part de `solution/splash-onboarding`, `feature/maison` de `solution/auth`.
Un étudiant en retard repart d'une base correcte en changeant de branche (ou de **tag**).

Commandes :
```
tools/branches.sh                      # carte + état de l'arbre
tools/goto.sh starter auth             # -> feature/auth
tools/goto.sh solution splash-onboarding
tools/goto.sh auth-step-03             # -> un tag de rattrapage
tools/diff-starter-solution.sh auth    # ce que tu vas coder en live
tools/check-all.sh                     # vérifie l'attente pédagogique (voir § Vérif)
```

---

## 2. Déroulé — SÉANCE 1 (3 h)

Départ : chaque étudiant sur **`feature/splash-onboarding`** (fourni au début).

### Partie A — Splash + Onboarding (≈ 55 min) · tags `splash-step-01..04`
| Étape | Ce que tu montres / tapes | Les étudiants | Durée |
|---|---|---|---|
| S1-01 | `OnboardingRepository` + DataStore (lire/écrire le drapeau « vu ») ; module Hilt | suivent, font passer `OnboardingRepositoryTest` au vert | 15 |
| S1-02 | `RootViewModel` → `StartDestination` (combine onboardingSeen) ; `setKeepOnScreenCondition` | font passer `RootViewModelTest` | 12 |
| S1-03 | `OnboardingScreen` : `HorizontalPager` 3 pages, indicateur, « Passer »/« Suivant »/« Commencer » | complètent les `TODO(S1-03)` | 20 |
| S1-04 | Branchement navigation (onboarding → auth/home, `popUpTo`) | vérifient le parcours | 8 |

**Décrochages probables** : DataStore (importer `preferencesDataStore`), `collectAsStateWithLifecycle`,
splash qui ne se referme pas (condition mal reliée). *Plan B* : `tools/goto.sh solution/splash-onboarding`
puis repartir de `feature/auth`.

### Partie B — Écrans Auth sans Firebase (≈ 60 min) · tags `auth-step-01..03`
| Étape | Live | Étudiants | Durée |
|---|---|---|---|
| S1-05 | `core/Validators.kt` (email, mot de passe ≥ 8, confirmation, pseudo) | font passer `ValidatorsTest` (rouge → vert) | 15 |
| S1-06 | `AuthUiState` **unique** → les 5 états ; `LoginScreen`/`SignupScreen` ; `@Preview` des états | complètent l'UI, observent les `@Preview` | 30 |
| S1-07 | Validation branchée au clic (sans réseau encore) | testent les erreurs de champ | 12 |

### Partie C — Firebase Auth (≈ 50 min) · tags `auth-step-04..06`
| Étape | Live | Étudiants | Durée |
|---|---|---|---|
| S1-08 | `AuthRepository` + `FakeAuthRepository` + module Hilt (sélection Fake/Firebase) | | 12 |
| S1-09 | `FirebaseAuthRepository` + **mapping des erreurs** (fonction pure) | font passer `AuthErrorMapperTest` | 18 |
| S1-10 | `AuthViewModel` (validation → repo → `isLoading`/erreur/succès) ; nav connecté/déconnecté | font passer `AuthViewModelTest` | 15 |
| S1-11 | Accueil « Bonjour {pseudo} » + déconnexion (`CcConfirmDialog`) | parcours complet | 5 |

**Marge ≈ 15 min.** **Décrochages** : SDK, `google-services.json`, SHA-1, émulateur Auth (hôte
`10.0.2.2`). *Plan B réseau* : le mode Fake, actif par défaut (compte `demo@cachecrout.app` / `motdepasse1`).

---

## 3. Déroulé — SÉANCE 2 (3 h)

Départ : **`feature/maison`** (part de `solution/auth`).

| Partie | Étapes | Contenu | Durée |
|---|---|---|---|
| A | `maison-step-01..02` | Domaine `House` + `HouseRepository` + `InMemory` (Coloc des Lilas / 4827) + générateur de code ; écran **Choix** (2 cartes héros) | 40 |
| B | `maison-step-03..04` | **Créer** (champ + compteur 30) ; **Succès** (code 4 tuiles, Copier/Partager) | 50 |
| C | `maison-step-05..06` | **Rejoindre** (`PinRow` + `NumericKeypad` + `JoinHouseViewModel`, 4 états) | 60 |
| D | `maison-step-07` | Garde de navigation `StartDestination` complet + accueil avec nom/code de maison ; passe accessibilité (200 %) | 30 |

Tests à faire passer : `HouseCodeGeneratorTest`, `HouseRepositoryTest`, `JoinHouseViewModelTest`,
`StartDestinationTest`.

---

## 4. Fin de séance — correction et distribution

Je **ne fais pas** ces merges moi-même : `main` reste le socle jusqu'à ce que **toi** y fusionnes
la correction, après la séance, devant les étudiants.

```
# Fin de séance 1 :
git checkout main
git merge --no-ff solution/splash-onboarding
git merge --no-ff solution/auth
git push origin main          # distribue la correction aux étudiants

# Fin de séance 2 :
git checkout main
git merge --no-ff solution/maison
git push origin main
```

Distribution d'une base « propre » (sans historique ni solutions) : `tools/new-student-copy.sh`.

---

## 5. Push (rappel politique)

- Poussés : `main`, `feature/*`.
- **Non poussés** (dépôt **public**) : `solution/*`, tags `*-step-*`. Pour les publier, rendre le
  dépôt privé puis `git push origin --tags` et `git push origin 'refs/heads/solution/*'`.
- **Jamais** de `--force`, de réécriture d'historique après push, ni de suppression de branche distante.

---

## 6. Vérification (`tools/check-all.sh`)

Attendu : `main` + `solution/*` **entièrement verts** ; `feature/*` **compilent et passent Lint**
mais leurs tests « À compléter » sont **rouges** (c'est le travail du cours). Le script sort en
erreur si l'attente n'est pas respectée.

---

## 7. Trois risques à vérifier à la main avant la séance 1

1. **Firebase** : tester les 3 modes la veille (réel / émulateur / fake) sur la machine de la salle.
2. **Appareil/émulateur** : `./gradlew installDebug` fonctionne (un AVD démarré, `adb devices` non vide).
3. **Tests Compose** : non exécutés ici (aucun appareil au moment de la préparation) — les lancer
   une fois sur un émulateur avant le cours (`./gradlew connectedDebugAndroidTest`).
