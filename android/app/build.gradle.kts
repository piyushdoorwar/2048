plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// RL-01: version name from the release tag (CI sets TWOFOLD_VERSION from `v1.2.3`),
// version code = major*10000 + minor*100 + patch. Local builds are 0.0.0-dev / 1.
val twofoldVersion: String = System.getenv("TWOFOLD_VERSION") ?: "0.0.0-dev"
val twofoldVersionCode: Int = Regex("""^(\d+)\.(\d+)\.(\d+)$""").matchEntire(twofoldVersion)
    ?.destructured?.let { (major, minor, patch) -> major.toInt() * 10000 + minor.toInt() * 100 + patch.toInt() }
    ?: 1

// RL-04: upload signing only from CI secrets, passed as environment variables.
val uploadSigning = listOf(
    "TWOFOLD_UPLOAD_KEYSTORE_FILE",
    "TWOFOLD_UPLOAD_KEYSTORE_PASSWORD",
    "TWOFOLD_UPLOAD_KEY_ALIAS",
    "TWOFOLD_UPLOAD_KEY_PASSWORD",
).associateWith { System.getenv(it) }
val hasUploadSigning = uploadSigning.values.all { !it.isNullOrBlank() }

android {
    namespace = "com.piyushdoorwar.twofold"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "com.piyushdoorwar.twofold"
        minSdk = 26
        targetSdk = 37
        versionCode = twofoldVersionCode
        versionName = twofoldVersion
    }

    signingConfigs {
        if (hasUploadSigning) {
            create("upload") {
                storeFile = file(uploadSigning.getValue("TWOFOLD_UPLOAD_KEYSTORE_FILE")!!)
                storePassword = uploadSigning["TWOFOLD_UPLOAD_KEYSTORE_PASSWORD"]
                keyAlias = uploadSigning["TWOFOLD_UPLOAD_KEY_ALIAS"]
                keyPassword = uploadSigning["TWOFOLD_UPLOAD_KEY_PASSWORD"]
            }
        }
    }

    buildTypes {
        release {
            // NF-05: minified and resource-shrunk.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hasUploadSigning) signingConfig = signingConfigs.getByName("upload")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    lint {
        abortOnError = true
        checkDependencies = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":game"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.datastore.preferences)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}
