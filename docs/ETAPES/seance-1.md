# Séance 1 — Splash, Onboarding et Authentification

**Branche de départ** : `feature/splash-onboarding` (puis `feature/auth`).
**But** : lancer l'app, faire défiler l'onboarding, s'inscrire et se connecter avec Firebase.

> Chaque partie à coder est marquée `TODO(S1-xx)` dans le code : *quoi faire*, *où chercher*,
> *résultat attendu*. Les tests « À compléter » sont **rouges** au départ et deviennent **verts**
> quand votre code est correct. En retard ? Changez de branche/tag (voir fin de fiche).

---

## Partie A — Splash + Onboarding

### S1-01 · Persistance « onboarding vu » (DataStore)
- **Notion** : DataStore Preferences, `Flow`, injection Hilt.
- **À faire** : implémenter `OnboardingRepository` (lire/écrire un booléen) avec DataStore.
- **Réussite** : `OnboardingRepositoryTest` passe au vert.

### S1-02 · Décision de départ (`RootViewModel`)
- **Notion** : `StateFlow`, `combine`, `sealed interface` (`StartDestination`), splash retenu.
- **À faire** : calculer `StartDestination` à partir de `onboardingSeen` ; garder le splash tant
  que l'état est `Loading` (`setKeepOnScreenCondition`).
- **Réussite** : `RootViewModelTest` passe au vert.

### S1-03 · Écran d'onboarding
- **Notion** : `HorizontalPager`, `remember`, state hoisting, `@Preview`.
- **À faire** : pager 3 pages (illustrations `ill_onboarding_*`), indicateur (capsule active),
  boutons « Passer » / « Suivant » / « Commencer ».
- **Réussite** : les 3 pages défilent ; « Passer » saute à l'auth ; `@Preview` clair + sombre OK.

### S1-04 · Branchement navigation
- **À faire** : onboarding terminé → marque le drapeau + va à l'auth (ou l'accueil) avec `popUpTo`.
- **Réussite** : après l'onboarding, le bouton « Retour » ne revient pas au splash.

---

## Partie B — Écrans Connexion / Inscription (sans Firebase)

### S1-05 · Validateurs (Kotlin pur)
- **Notion** : fonctions pures testables, `core/Validators.kt`.
- **À faire** : `validateEmail`, `validatePassword` (≥ 8), `validatePasswordConfirmation`,
  `validatePseudo` (non vide, ≤ 30).
- **Réussite** : `ValidatorsTest` passe au vert.

### S1-06 · UiState unique + écrans
- **Notion** : un **seul** `AuthUiState` produit les **5 états** (vide, rempli, erreur de champ,
  erreur globale, chargement). Pas 5 écrans.
- **À faire** : `LoginScreen` et `SignupScreen` (en-tête `AuthHeroShape`, `CcTextField`,
  `CcPasswordField`, `CcButton`, `ErrorCard`). Page debug `auth-states` + `@Preview` des 5 états.
- **Réussite** : la page debug montre les 5 états côte à côte, clair + sombre.

### S1-07 · Validation au clic
- **À faire** : au clic, valider → afficher erreurs de champ / `ErrorCard`.
- **Réussite** : un email invalide affiche le message sous le champ ; focus conservé.

---

## Partie C — Firebase Auth

### S1-08 · `AuthRepository` + `FakeAuthRepository`
- **Notion** : interface dans `domain`, implémentations dans `data`, sélection par Hilt.
- **Réussite** : l'app compile ; en mode `-PuseFakeAuth=true` on peut créer un compte local.

### S1-09 · `FirebaseAuthRepository` + mapping des erreurs
- **Notion** : `FirebaseAuth`, `updateProfile(displayName)`, fonction pure de mapping.
- **À faire** : traduire les codes Firebase en messages FR (email invalide, identifiants
  incorrects, email déjà utilisé, mot de passe faible, réseau, trop de tentatives, défaut).
- **Réussite** : `AuthErrorMapperTest` passe au vert.

### S1-10 · `AuthViewModel`
- **Notion** : validation → repo → `isLoading`/erreur/succès ; événement de navigation (`Channel`).
- **Réussite** : `AuthViewModelTest` (succès + erreurs, avec `FakeAuthRepository`) passe au vert.

### S1-11 · Accueil + déconnexion
- **À faire** : « Bonjour {pseudo} » + bouton « Se déconnecter » (`CcConfirmDialog`).
- **Réussite** : connexion → accueil ; déconnexion → écran de connexion.

---

## Critères de réussite de la séance
`./gradlew testDebugUnitTest` **tout vert**, et parcours onboarding → inscription → connexion →
déconnexion fonctionnel (mode émulateur Auth ou Fake).

## En retard ?
- Repartir d'une base correcte : `tools/goto.sh solution splash-onboarding` ou un tag
  (`tools/goto.sh auth-step-05`).
- Pour la partie C sans réseau : `./gradlew installDebug -PuseFakeAuth=true`.
