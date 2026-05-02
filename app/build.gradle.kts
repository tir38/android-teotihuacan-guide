import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.sqldelight)
}

android {
    namespace = "io.jasonatwood.android.audioguide"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "io.jasonatwood.android.audioguide"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Read the Maps API key from local.properties and inject it into the manifest.
        // Note: project.findProperty() reads gradle.properties, not local.properties,
        // so we load the file explicitly here.
        val localProps = Properties().also { props ->
            rootProject.file("local.properties").takeIf { it.exists() }
                ?.inputStream()?.use { props.load(it) }
        }
        val mapsApiKey = localProps.getProperty("MAPS_API_KEY") ?: ""
        check(mapsApiKey.isNotBlank() && mapsApiKey != "YOUR_MAPS_API_KEY_HERE") {
            "\n\nMissing Maps API key!\nAdd the following to local.properties:\n  MAPS_API_KEY=your_key_here\n"
        }
        manifestPlaceholders["mapsApiKey"] = mapsApiKey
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// SQLDelight: generates typed Kotlin query functions from .sq files.
sqldelight {
    databases {
        create("AppDatabase") {
            packageName.set("io.jasonatwood.android.audioguide.data")
            version = 3
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Google Maps (satellite view, markers, location)
    implementation(libs.play.services.maps)
    implementation(libs.maps.compose)

    // SQLDelight (site database)
    implementation(libs.sqldelight.android.driver)

    debugImplementation(libs.androidx.compose.ui.tooling)
}
