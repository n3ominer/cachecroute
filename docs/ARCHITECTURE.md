# Architecture

Projet **mono-module** (`app`), **MVVM léger**, découpage **par feature**. Objectif : tout
s'explique au tableau en 5 minutes. Pas de use-cases superflus, pas de multi-modules.

## Couches

```
┌─────────────────────────────────────────────────────────────┐
│ presentation   Écrans Compose + ViewModel + UiState          │
│                (StateFlow<UiState>, collectAsStateWithLifecycle)│
├─────────────────────────────────────────────────────────────┤
│ domain         Modèles + INTERFACES de repository            │
│                (pur Kotlin, testable, sans Android)          │
├─────────────────────────────────────────────────────────────┤
│ data           Implémentations : Firebase / InMemory / Fake  │
│                / DataStore                                   │
└─────────────────────────────────────────────────────────────┘
        ▲ Hilt injecte les interfaces depuis `di/`
```

Flux typique d'une action utilisateur :

```
Écran (Composable)
   │  événement (clic)
   ▼
ViewModel  ──valide──►  core/Validators (Kotlin pur)
   │  appelle
   ▼
Repository (interface, domain)
   │  implémentée par
   ▼
FirebaseAuthRepository / FakeAuthRepository / InMemoryHouseRepository / DataStore
   │  renvoie un résultat
   ▼
ViewModel met à jour  StateFlow<UiState>
   │
   ▼
Écran se recompose (chargement / données / erreur)
```

## Arborescence

```
com/cachecrout/app/
  CacheCroutApp.kt        @HiltAndroidApp
  MainActivity.kt         splash + edge-to-edge + setContent { CacheCroutTheme { AppRoot() } }
  di/                     modules Hilt (DataStore, Auth, House…)   ← ajoutés par les features
  navigation/             Routes.kt (typées), AppNavHost.kt, RootViewModel.kt
  core/                   utilitaires (Validators…)                ← ajoutés par les features
  ui/theme/               ← design system (kit)
  ui/components/           ← design system (kit)
  features/
    home/presentation/    écran d'accueil (placeholder puis {pseudo} + maison)
    onboarding/{presentation,data,domain}/
    auth/{presentation,data,domain}/
    house/{presentation,data,domain}/
```

> Dans le **socle** (`main`), seuls `ui/`, `navigation/` (minimal) et `features/home/` existent.
> Chaque feature ajoute ses dossiers `presentation/domain/data` et, si besoin, un module `di/`.

## Navigation et décision de départ

```
Splash (système, retenu tant que l'état n'est pas lu)
   │
   ▼
RootViewModel ── combine(onboardingSeen, session auth, maison) ──► StartDestination
   │
   ├─ Loading    → rien (le splash reste)
   ├─ Onboarding → pager 3 pages ──► Auth
   ├─ Auth       → Connexion ⇄ Inscription ──► (Maison ou Home)
   ├─ House      → Choix → Créer/Rejoindre ──► Home
   └─ Home       → accueil (placeholder)
```

Le `RootViewModel` est **le seul endroit** qui décide de l'écran de départ (tableau de
vérité commenté dans le code). On préfère ce calcul explicite d'état à un `redirect` de
routeur : c'est plus lisible et testable (un test par combinaison).

## Conventions d'état

- `UiState` = `data class` immuable (ou `sealed interface` pour des états disjoints).
- Événements ponctuels (navigation, snackbar) : un **`Channel` → `Flow`** consommé une fois
  (patron unique, commenté dans `AuthViewModel`).
- Jamais de logique métier dans un `@Composable` ; jamais de `GlobalScope`.
