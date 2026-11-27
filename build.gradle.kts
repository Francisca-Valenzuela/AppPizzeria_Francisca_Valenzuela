// Top-level build file where you can add configuration options common to all sub-projects/modules.
// Aquí solo se declaran los plugins (con `apply false`); cada módulo aplica los que necesita.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
