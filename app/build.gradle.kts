import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Chave de assinatura local (fora do repositório). Sem ela, o release fica sem assinatura.
val signingProps = Properties().apply {
    providers.gradleProperty("nicktv.signing").orNull
        ?.let { file(it) }
        ?.takeIf { it.isFile }
        ?.inputStream()
        ?.use { load(it) }
}

android {
    namespace = "com.nicktv.launcher"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.nicktv.launcher"
        minSdk = 26
        targetSdk = 34
        versionCode = 5
        versionName = "0.3.1-alpha"
    }

    signingConfigs {
        if (!signingProps.isEmpty) {
            create("release") {
                storeFile = file(signingProps.getProperty("storeFile"))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".smartwebpreview"
            versionNameSuffix = "-preview"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
