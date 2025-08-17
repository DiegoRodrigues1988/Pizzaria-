plugins {
    alias(libs.plugins.android.application)
    // ADICIONE ESTA LINHA: Plugin do Google Services
    id("com.google.gms.google-services")
}

android {
    namespace = "com.diego.example.pizzaria_app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.diego.example.pizzaria_app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // ADICIONE ESTAS LINHAS: Dependências do Firebase
    // O 'BOM' gerencia as versões de todas as bibliotecas Firebase para que sejam compatíveis
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))

    // Dependência para o Firebase Authentication
    implementation("com.google.firebase:firebase-auth")
}
