// Fichier racine : on déclare les plugins (sans les appliquer ici) pour fixer leurs versions.
plugins {
    alias(libs.plugins.android.application) apply false
    // NB : AGP 9.x embarque le support Kotlin (plugin « kotlin.android » inutile et en conflit).
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.google.services) apply false
}
