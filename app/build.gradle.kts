import java.util.Properties

plugins {
    id("com.android.application")
}

// google-services.json 不進版控。有檔案才套用 plugin，
// 沒拿到檔案的組員仍可編譯執行，只是推播停用。
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

// Google Maps 金鑰不進版控，從 local.properties 讀取（見 PLAN.md「環境設定」）
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val mapsApiKey: String = localProperties.getProperty("MAPS_API_KEY") ?: ""

android {
    namespace = "tw.weathermap.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "tw.weathermap.app"   // ⚠ 一旦上傳 Firebase／綁 Maps 金鑰後不可再改
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")

    // 課堂技術：Google Map (Lab10) —— 課堂技術一
    implementation("com.google.android.gms:play-services-maps:19.0.0")

    // 外部 API：OkHttp 網路請求 + GSON JSON 解析 (Lab12)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.11.0")

    // 課外技術：Lottie 向量動畫
    implementation("com.airbnb.android:lottie:6.6.0")

    // 課外技術：Firebase Messaging（執行時需要 app/google-services.json 才會啟用）
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))
    implementation("com.google.firebase:firebase-messaging")
}
