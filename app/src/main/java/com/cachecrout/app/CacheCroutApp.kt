package com.cachecrout.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Point d'entrée de l'application.
 *
 * PÉDAGO : `@HiltAndroidApp` génère le conteneur Hilt racine (le graphe de dépendances
 * de toute l'app). C'est la seule chose à faire pour « brancher » Hilt ; les modules
 * (`di/`) et les points d'injection (`@AndroidEntryPoint`, `@HiltViewModel`) viennent
 * ensuite, feature par feature.
 */
@HiltAndroidApp
class CacheCroutApp : Application()
