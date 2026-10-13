# Design system « Fournil »

Le thème et les composants viennent du **kit UI** fourni (`../cachecrout-handoff/`). On les a
**intégrés tels quels** ; ce document rappelle comment s'en servir et liste les corrections
qu'il a fallu apporter pour compiler.

## Utilisation

- On enveloppe tout dans `CacheCroutTheme { … }` (`ui/theme/Theme.kt`).
- **Couleurs** : `MaterialTheme.colorScheme.*` (rôles Material 3) ou `MaterialTheme.cacheCrout.*`
  (rôles étendus : `success`, `warning`, `halo`, `skeleton`, `shadowTint`). **Aucun hexadécimal**
  hors de `ui/theme/Color.kt`.
- **Typographie** : `MaterialTheme.typography.*` (Young Serif pour les titres/chiffres, Hanken
  Grotesk pour le reste) ou `CacheCroutText.*` (`pinDigit`, `numeralHero`, `wordmark`…).
- **Formes / espacements / dimensions** : `MaterialTheme.shapes.*`, `Spacing.*`, `Dimens.*`.
- **Élévation** : `Modifier.ccShadow(Elevation.card, shape)` (ombre chaude ; pas d'élévation
  tonale M3 — `surfaceTint` est transparent).
- **Composants** : voir `ui/components/` (Buttons, TextFields, PinCode, Feedback, Bars, Dialogs,
  Illustrations…). On **étend** un composant, on n'en recrée pas.
- **Icônes** : `res/drawable/ic_*.xml` ; **illustrations** : `Illustration(R.drawable.ill_…)`.
- **Textes** : `stringResource(...)` (FR par défaut, EN dans `values-en`).

Règle d'or : **aucune couleur / police / taille / rayon / espacement en dur** dans `features/**`.

## Polices

Les vraies polices de marque sont fournies et intégrées (`res/font/`) :
**Young Serif** (Regular) et **Hanken Grotesk** (400/500/600/700). Licences **SIL OFL 1.1**
dans `docs/licences-polices/`.

## Écarts avec le kit (corrections pour compiler)

Le kit a été écrit sans SDK Android (jamais compilé). Bonne surprise : contre le Compose BOM
`2026.02.01` / Material 3 de ce projet, **tout le code Kotlin du kit compile sans modification**
(aucun changement de dimensions, de couleurs ni de comportement). Les seules adaptations ont été
**au niveau du build / de l'hôte**, pas du design :

| Point | Correction | Raison |
|---|---|---|
| JVM du démon Gradle | Suppression de `gradle/gradle-daemon-jvm.properties` (forçait JDK 25) | Seul le **JDK 17** est requis/installé (cf. prompt) |
| Plugin Kotlin | On **n'applique pas** `org.jetbrains.kotlin.android` | AGP 9.x **embarque** Kotlin (conflit d'extension `kotlin`) |
| KSP + Kotlin intégré | `android.disallowKotlinSourceSets=false` dans `gradle.properties` | KSP ajoute ses sources via `kotlin.sourceSets`, interdit par défaut |
| `firebase-auth` | `-Xskip-metadata-version-check` | `firebase-auth` (BoM 35) est compilé avec des métadonnées Kotlin plus récentes que le Kotlin d'AGP 9.4.1 |
| `MainActivity` | `ComponentActivity` (et non `AppCompatActivity`) | Le thème de marque hérite d'un thème **Material**, pas AppCompat. Le changement de thème/langue *dans l'app* (Réglages) est hors périmètre ; il demandera `AppCompatActivity`. |

Avertissements de compilation **bénins** laissés tels quels :
- `Bars.kt` : cible d'annotation (évolution future de Kotlin, KT-73255).
- `Theme.kt` : `window.statusBarColor` / `navigationBarColor` dépréciés (edge-to-edge gère déjà
  la transparence ; sans effet visuel).

## Captures de référence

Le handoff annonce des captures `previews/screens/{clair,sombre}/`. Au moment de l'intégration,
**comparer chaque écran** à sa capture (marges, rayons, couleurs par rôle, textes) selon la
recette `HANDOFF-UI § 12`. Les `@Preview` clair + sombre sont fournis pour chaque écran du
périmètre.
