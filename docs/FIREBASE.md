# Firebase Authentication — mise en place et dépannage

Trois modes d'exécution, du plus robuste au plus réel :

| Mode | Commande | Quand |
|---|---|---|
| **Fake (hors réseau)** — *défaut* | `./gradlew installDebug` | Sans réseau ni projet Firebase : l'app tourne telle quelle |
| **Émulateur Auth** | `./gradlew installDebug -PuseFakeAuth=false -PuseAuthEmulator=true` | En salle, sans compte réel, contrôle total |
| **Réel** | `./gradlew installDebug -PuseFakeAuth=false` | Vrai projet Firebase (vrai `google-services.json`) |

Compte de démonstration du mode Fake : **`demo@cachecrout.app` / `motdepasse1`**.

> Pourquoi le Fake par défaut ? Le `google-services.json` versionné ne contient que des valeurs
> factices : sans vrai fichier, le mode Réel ne peut pas authentifier. La version iOS fait le même
> choix (`AppDependencies` y injecte `FakeAuthService` par défaut).

---

## A. Créer le vrai projet Firebase (fait par le prof, une fois)

> Je ne peux pas créer le projet à ta place : le `google-services.json` du dépôt contient des
> **valeurs factices** (projet `demo-cachecrout`). À remplacer par le vrai fichier.

1. [console.firebase.google.com](https://console.firebase.google.com) → **Ajouter un projet**
   (ex. `cachecrout`). Désactiver Google Analytics (inutile ici).
2. **Authentication → Commencer → Sign-in method → E-mail/Mot de passe → Activer.**
3. **Ajouter une application Android** : nom du package **`com.cachecrout.app`**.
4. **SHA-1** (recommandé) : l'empreinte de la clé de debug —
   ```
   ./gradlew signingReport        # repère SHA1 de la variante debug
   # ou :
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey \
           -storepass android -keypass android
   ```
   Coller le SHA-1 dans les paramètres de l'app Android (facultatif pour Email/Password, utile
   pour d'autres fournisseurs).
5. **Télécharger `google-services.json`** et le placer dans `app/`.
6. Dire à Git de ne pas écraser/committer le vrai fichier :
   ```
   git update-index --skip-worktree app/google-services.json
   ```

---

## B. Émulateur Firebase Auth (recommandé en cours)

Permet de créer des comptes sans Internet ni vrai projet. `firebase.json` est déjà fourni.

1. Installer la CLI : `npm i -g firebase-tools` (une fois).
2. Lancer l'émulateur Auth :
   ```
   firebase emulators:start --only auth
   ```
   Interface sur `http://localhost:4000`, service Auth sur le port `9099`.
3. Lancer l'app en pointant vers l'émulateur :
   ```
   ./gradlew installDebug -PuseAuthEmulator=true
   ```
   - Sur **émulateur Android**, `10.0.2.2` = la machine hôte (valeur par défaut).
   - Sur **appareil physique** (même Wi-Fi), préciser l'IP de la machine :
     ```
     ./gradlew installDebug -PuseAuthEmulator=true -PauthEmulatorHost=192.168.1.42:9099
     ```

Le branchement se fait dans le code via `Firebase.auth.useEmulator(host, port)` quand
`BuildConfig.USE_AUTH_EMULATOR` est vrai (voir `di/AuthModule`).

---

## C. Plan B sans réseau : Fake

```
./gradlew installDebug
```
Hilt injecte alors `FakeAuthRepository` (en mémoire) au lieu de l'implémentation Firebase.
Idéal si le Wi-Fi de la salle tombe : l'inscription/connexion fonctionnent en local.

---

## Dépannage (salle de cours)

| Symptôme | Cause probable | Solution |
|---|---|---|
| `installDebug` échoue : `google-services.json` invalide | vrai fichier manquant | rester sur le mode Fake (défaut) ou utiliser `-PuseAuthEmulator=true` |
| L'app ne joint pas l'émulateur (`NETWORK_ERROR`) | mauvais hôte | appareil physique : `-PauthEmulatorHost=<IP machine>:9099` ; émulateur Android : `10.0.2.2:9099` |
| Wi-Fi de la salle capricieux | réseau filtré | **plan B** : mode Fake (défaut, sans option) |
| `EMAIL_EXISTS` en boucle sur l'émulateur | comptes persistés | relancer l'émulateur sans `--import`, ou vider dans l'UI `localhost:4000` |
| Trop de tentatives (`TOO_MANY_REQUESTS`) | essais répétés en vrai | passer à l'émulateur |
