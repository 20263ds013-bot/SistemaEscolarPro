plugins {
    id("com.android.application")
}

android {
    namespace = "mx.sistemaescolarpro.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "mx.sistemaescolarpro.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    sourceSets.getByName("main") {
        // Reutiliza los modelos, reglas, autenticación y persistencia Java del proyecto.
        java.srcDir("../../src/main/java")
        java.exclude("mx/sistemaescolarpro/ui/**")
        java.exclude("mx/sistemaescolarpro/Main.java")
        assets.srcDir("src/main/assets")
    }
}


dependencies {
    // Proporciona APIs recientes de Java en dispositivos anteriores a las versiones que las incluyen.
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.3")
}
