# CacheCrout

Application Android **pédagogique** (Kotlin · Jetpack Compose · Material 3) servant de
support à deux séances de cours de 3 h. Elle gère le stock alimentaire partagé d'un
foyer ; **seules** les parties suivantes sont implémentées dans le cours :

1. **Splash + Onboarding** (pager 3 pages)
2. **Connexion / Inscription** avec **Firebase Authentication**
3. **Section « Maison »** (créer / rejoindre, code d'invitation à 4 chiffres)

Les onglets Stock / Courses / Chat / Réglages ne font **pas** partie du périmètre : on
s'arrête à un écran d'accueil minimal.

## Où en est-on

> **Branche `main` = socle.** Projet Gradle complet, design system intégré, Hilt +
> Firebase câblés, écran d'accueil neutre. C'est la base distribuée aux étudiants au
> début de la séance 1. (Cette section est la seule à changer d'une branche à l'autre.)

## Lancer le projet

Prérequis : **JDK 17**, Android Studio (ou SDK Android + `local.properties` avec
`sdk.dir`), un émulateur ou un appareil.

```bash
# Compiler
./gradlew assembleDebug

# Lancer les tests unitaires
./gradlew testDebugUnitTest

# Trois modes d'authentification (voir docs/FIREBASE.md) :
./gradlew installDebug                                            # DÉFAUT : FakeAuthRepository, aucun réseau (demo@cachecrout.app / motdepasse1)
./gradlew installDebug -PuseFakeAuth=false -PuseAuthEmulator=true # Émulateur Firebase Auth (10.0.2.2:9099)
./gradlew installDebug -PuseFakeAuth=false                        # Firebase réel (nécessite un vrai google-services.json)
```

## Structure du dépôt

```
app/            module Android unique (MVVM + découpage par feature)
docs/           documentation pédagogique (prof, étapes, architecture, design, firebase)
tools/          scripts de navigation entre branches et de vérification
.github/        intégration continue
../cachecrout-handoff/   spécification UI et tokens (hors module)
```

## Carte des branches

| Branche | Rôle |
|---|---|
| `main` | Socle (distribué au début de la séance 1) |
| `feature/splash-onboarding` | Starter séance 1 · partie A |
| `solution/splash-onboarding` | Correction partie A |
| `feature/auth` | Starter séance 1 · parties B et C |
| `solution/auth` | Correction fin de séance 1 |
| `feature/maison` | Starter séance 2 |
| `solution/maison` | Correction fin de séance 2 |

> Le dépôt distant étant **public**, les branches `solution/*` et les tags de rattrapage
> ne sont **pas** poussés (les étudiants verraient la correction). Ils existent en local.
> Détails : `docs/PROFESSEUR.md`.

## Licences

- Code : **MIT** (voir `LICENSE`).
- Polices de marque Young Serif & Hanken Grotesk : **SIL OFL 1.1** (à ajouter dans
  `app/src/main/res/font/` ; le projet utilise pour l'instant les polices système, voir
  `docs/DESIGN-SYSTEM.md`).
