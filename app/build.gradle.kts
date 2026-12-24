plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services") apply false
    id("com.google.firebase.crashlytics") apply false
}

val isTecyTest = (findProperty("tecyTest")?.toString()?.toBoolean() == true) ||
    (System.getenv("TECY_TEST") == "true")

if (!isTecyTest) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

android {
    namespace = "com.tecymisut.player"
    compileSdk = 35

    defaultConfig {
        applicationId = if (isTecyTest) "com.tecymisut.player.test" else "com.tecymisut.player"
        manifestPlaceholders["appName"] = if (isTecyTest) "TecyTest" else "Tecymisut"
        buildConfigField("Boolean", "IS_TECY_TEST", isTecyTest.toString())
        minSdk = 26
        targetSdk = 35
        val ciBuild = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 6
        versionCode = ciBuild
        val baseVersionName = if (ciBuild <= 35) {
            "1.0.$ciBuild"
        } else {
            val offset = ciBuild - 36
            "1.${2 + offset / 36}.${offset % 36}"
        }
        versionName = if (isTecyTest) "$baseVersionName-tecytest" else baseVersionName

        // Tự động trích mục mới nhất từ RELEASE_NOTES.md vào BuildConfig để "Có gì mới" luôn khớp bản vừa cập nhật
        val latestReleaseSection = run {
            val notesFile = rootProject.file("RELEASE_NOTES.md")
            if (!notesFile.exists()) ""
            else {
                val lines = notesFile.readLines(Charsets.UTF_8)
                val out = mutableListOf<String>()
                var started = false
                for (line in lines) {
                    val trimmed = line.trim()
                    if (trimmed.startsWith("### ")) {
                        if (started) break
                        started = true
                        out += trimmed
                    } else if (started) {
                        if (trimmed == "---") break
                        out += line
                    }
                }
                out.joinToString("\n").trim()
            }
        }
        val escapedNotes = latestReleaseSection
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\r", "")
            .replace("\n", "\\n")
        buildConfigField("String", "WHATS_NEW_MARKDOWN", "\"$escapedNotes\"")

        // Chỉ đóng gói arm64-v8a cho điện thoại Android hiện đại để APK siêu nhẹ
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }

    signingConfigs {
        create("release") {
            val envPath = System.getenv("ANDROID_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
            storeFile = if (envPath != null) file(envPath) else file("tecymisut-signing.p12")
            storeType = "PKCS12"
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() } ?: "tecymisut"
            keyAlias = System.getenv("ANDROID_KEY_ALIAS")?.takeIf { it.isNotBlank() } ?: "tecymisut"
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD")?.takeIf { it.isNotBlank() } ?: "tecymisut"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Dùng chung 1 chứng chỉ cố định để các bản sau cập nhật đè trực tiếp không phải gỡ app
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Dùng chung kho lời New Wave JSON & khung vector Lottie với Web/Windows (không lặp dữ liệu 2 nơi)
    sourceSets {
        getByName("main") {
            resources.srcDir("../web/data")
            assets.srcDir("../web/assets/lottie")
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/DEPENDENCIES",
                "DebugProbesKt.bin"
            )
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Media3 ExoPlayer + MediaSession + HLS (chạy nền + màn hình khoá + điều khiển tai nghe)
    val media3 = "1.5.1"
    implementation("androidx.media3:media3-exoplayer:$media3")
    implementation("androidx.media3:media3-exoplayer-hls:$media3")
    implementation("androidx.media3:media3-session:$media3")
    implementation("androidx.media3:media3-datasource-okhttp:$media3")

    // Giải mã luồng YouTube chuẩn (signature + n-param + chống lỗi 403)
    implementation("com.github.TeamNewPipe:NewPipeExtractor:v0.27.1")
    // Khung avatar chuyển động vector sắc nét (Lottie 60fps không vỡ hình)
    implementation("com.airbnb.android:lottie-compose:6.6.6")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs_nio:2.1.4")

    // Tải ảnh siêu nhẹ + trích màu chủ đạo ảnh bìa
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("androidx.palette:palette-ktx:1.0.0")

    // Mạng & bất đồng bộ
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-guava:1.9.0")

    // Firebase Android: Analytics + Crashlytics + Remote Config + FCM Push (giữ Supabase cho dữ liệu/social)
    implementation(platform("com.google.firebase:firebase-bom:33.12.0"))
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-config")
    implementation("com.google.firebase:firebase-messaging")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
