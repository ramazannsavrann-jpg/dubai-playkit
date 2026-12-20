plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Play Store imzası: GitHub Secrets'tan gelir (UPLOAD_KEYSTORE_FILE, UPLOAD_STORE_PASSWORD,
// UPLOAD_KEY_ALIAS, UPLOAD_KEY_PASSWORD). Yoksa release, debug anahtarıyla imzalanır.
val uploadStoreFile: String? = System.getenv("UPLOAD_KEYSTORE_FILE")
val hasUploadKey = !uploadStoreFile.isNullOrBlank() && file(uploadStoreFile!!).exists()

android {
    namespace = "com.dubaiplaykit.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dubaiplaykit.app"
        minSdk = 26
        targetSdk = 36
        // Her GitHub Actions derlemesinde artar (Play aynı numarayı iki kez kabul etmez).
        versionCode = (System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 0) + 10
        versionName = "1.1.0"

        // AdMob kimlikleri (gerçek): AdMob'daki "DUBAI PlayKit" uygulaması.
        // Banner = "PlayKit Banner", Geçiş = "PlayKit Gecis".
        manifestPlaceholders["admobAppId"] = "ca-app-pub-9342840913722373~2925684145"
        buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-9342840913722373/7579245025\"")
        buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"ca-app-pub-9342840913722373/3607697077\"")
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        if (hasUploadKey) {
            create("upload") {
                storeFile = file(uploadStoreFile!!)
                storePassword = System.getenv("UPLOAD_STORE_PASSWORD")
                keyAlias = System.getenv("UPLOAD_KEY_ALIAS")
                keyPassword = System.getenv("UPLOAD_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // Debug derlemeleri her zaman Google'ın TEST reklamlarını gösterir
            // (gerçek reklama tıklamak AdMob hesabını riske atar).
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-3940256099942544/9214589741\"")
            buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"ca-app-pub-3940256099942544/1033173712\"")
        }
        release {
            // R8 küçültme: uygulama boyutunu ciddi oranda düşürür.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (hasUploadKey) signingConfigs.getByName("upload")
            else signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation(platform("androidx.compose:compose-bom:2025.05.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    // Reklam (AdMob) ve AB/İngiltere onay formu (UMP)
    implementation("com.google.android.gms:play-services-ads:24.4.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")

    testImplementation("junit:junit:4.13.2")
}
