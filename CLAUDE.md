# CacheCrout — guide pour l'assistant de code

Application pédagogique Android (Kotlin / Jetpack Compose / Material 3). Projet de
cours : gestion partagée du stock d'un foyer. **Périmètre des séances** : Splash +
Onboarding, Authentification (Firebase), section Maison. Les onglets Stock / Courses /
Chat / Réglages ne sont PAS implémentés (écran d'accueil placeholder).

- Package / applicationId : `com.cachecrout.app`
- Architecture : MVVM léger, découpage par feature (`presentation` / `domain` / `data`).
- DI : Hilt (KSP). Navigation : Navigation Compose, routes typées. Local : DataStore.
- Auth : `FakeAuthRepository` par défaut (hors réseau) ; Firebase Auth via `-PuseFakeAuth=false`.

Voir `docs/` : `PROFESSEUR.md`, `ARCHITECTURE.md`, `DESIGN-SYSTEM.md`, `FIREBASE.md`,
`ETAPES/`. Carte des branches dans `README.md` et `docs/PROFESSEUR.md`.

---

## UI — règles CacheCrout (direction « Fournil »)

Source de vérité visuelle : `../cachecrout-handoff/HANDOFF-UI.md` (spécification),
`design-tokens.json` (tokens). (Les captures `previews/screens/` annoncées dans le
handoff ne sont pas fournies ; voir `docs/DESIGN-SYSTEM.md`.)

**À respecter pour tout code d'interface :**

1. Toute UI est en Jetpack Compose + Material 3. On enveloppe l'app dans
   `CacheCroutTheme { … }` (`ui/theme/Theme.kt`).
2. **Aucune couleur en dur** : uniquement `MaterialTheme.colorScheme.*` ou
   `MaterialTheme.cacheCrout.*` (success, warning, halo, skeleton). Les hexadécimaux
   n'existent que dans `ui/theme/Color.kt`.
3. **Aucune police ni taille en dur** : `MaterialTheme.typography.*` ou
   `CacheCroutText.*`. Tout `TextStyle` Young Serif porte `fontFeatureSettings = "lnum"`.
4. **Formes, espacements, élévations** : `MaterialTheme.shapes.*`, `Spacing.*`,
   `Dimens.*`, `Elevation.*` (+ `Modifier.ccShadow`). Pas d'élévation tonale M3
   (`surfaceTint` est transparent).
5. **Cartes = `surfaceContainerLow`** ; lignes cochées / épuisées = `surfaceVariant`
   sans ombre ; navigation = `surfaceContainer`.
6. **Composants** : on utilise ceux de `ui/components/` (CcButton, CcTextField,
   PinRow, NumericKeypad, StateMessage…). On ne recrée pas un bouton/champ/carte dans
   un écran ; on étend le composant.
7. **Icônes** : `res/drawable/ic_*.xml` uniquement (trait 2 dp). Pas de
   `material-icons-extended`. Pas d'emoji comme glyphe d'interface.
8. **Illustrations** : `ill_*` / `obj_*` via `Illustration(...)`, sans `colorFilter`.
9. **Textes** : toujours `stringResource(...)` (FR par défaut, EN fourni).
10. **Accessibilité** : zones tactiles ≥ 48 dp ; `contentDescription` sur toute icône
    seule ; tailles en `sp`, hauteurs en `heightIn(min = …)` (jusqu'à 200 % de police) ;
    jamais la couleur seule pour porter un état ; contraste AA (paires `on*`).
11. **Animations** : durées / easings de `Motion.kt` ; désactivées si `useReducedMotion()`.
12. **Chaque écran ou composant nouveau** : `@Preview` clair + sombre.

En cas de doute sur une valeur : lire le § correspondant de `HANDOFF-UI.md` plutôt que
d'inventer.
