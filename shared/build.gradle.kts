plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    // Destino Android (AGP 9).
    androidLibrary {
        namespace = "es.ramongodos.entrenamientoapp.shared"
        compileSdk = 36
        minSdk = 26
    }
    // Destino escritorio (Windows, Linux y macOS).
    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.kotlinx.coroutines.core)
            implementation(compose.components.uiToolingPreview)


        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.core.ktx)
            implementation(libs.camerax.camera2)
            implementation(libs.camerax.lifecycle)
            implementation(libs.camerax.view)
            implementation(libs.mlkit.pose)
            implementation(compose.components.uiToolingPreview)

        }
        jvmMain.dependencies {
            implementation(libs.opencv)
            implementation(libs.vosk)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
    configurations.matching { it.name.contains("jvm", ignoreCase = true) || it.name.contains("Runtime", ignoreCase = true) }.configureEach {
        resolutionStrategy.force("net.java.dev.jna:jna:5.14.0")
    }
}
