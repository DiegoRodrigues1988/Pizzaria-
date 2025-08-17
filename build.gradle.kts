// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // ADICIONE ESTA LINHA: Plugin do Google Services para o Firebase
    alias(libs.plugins.google.gms.google.services) apply false
}
