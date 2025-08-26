import com.android.build.api.variant.BuildConfigField

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    id("com.google.gms.google-services")
    id("kotlin-parcelize")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.lingualink.app"
    compileSdk = 35

    androidComponents {
        val openRouterKey = property("openRouterKey")?.toString() ?: error(
            "You should add apikey into gradle.properties"
        )
        val yandexTranslateApiKey = property("yandexTranslateApiKey")?.toString() ?: error(
            "You should add apikey into gradle.properties"
        )


        onVariants { variant ->
            variant.buildConfigFields.put(
                "GPT_API_KEY",
                BuildConfigField(
                    "String",
                    "\"${openRouterKey}\"",
                    "API key for accessing the sevice"
                )
            )
            variant.buildConfigFields.put(
                "YANDEX_API_KEY",
                BuildConfigField(
                    "String",
                    "\"${yandexTranslateApiKey}\"",
                    "API key for accessing the sevice"
                )
            )
        }
    }

    packaging {
        resources {
            // Исключить дублирующиеся файлы META-INF/DEPENDENCIES
            excludes += "/META-INF/DEPENDENCIES"
            // Или объединить их (альтернатива, если исключение вызывает проблемы)
            // merges += "/META-INF/DEPENDENCIES"
        }
    }




    defaultConfig {
        applicationId = "com.lingualink.app"
        minSdk = 26
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.runtime.livedata)
    implementation(libs.androidx.ui.text.google.fonts)
    implementation(libs.firebase.database.ktx)
    implementation(libs.androidx.espresso.core)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.google.accompanist.systemuicontroller)

    implementation(libs.androidx.datastore.preferences)


    // Add the dependency for the Realtime Database library
    // When using the BoM, you don't specify versions in Firebase library dependencies


    //Room
    implementation(libs.room.core)
    ksp(libs.room.compiler)

    //Dagger
    implementation(libs.dagger.core)
    ksp(libs.dagger.compiler)

    //Hilt
    implementation("com.google.dagger:hilt-android:2.56")
    ksp("com.google.dagger:hilt-android-compiler:2.56")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    //Glide
    implementation(libs.glide.compose)
    //Retrofit
    implementation(libs.retorfit.core)
    implementation(libs.retorfit.gsonConverter)
    implementation(libs.okhttp3.okhttp.sse)

    //MaterialIcons
    implementation(libs.icons)

    implementation(libs.okhttp.logging.interceptor)


    //Navigation
    implementation(libs.navigation.compose)

    //coil
    implementation(libs.coil.compose)

    //Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth.ktx)
//    implementation(libs.firebase.database)
    implementation(libs.google.firebase.firestore.ktx)

    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")

    //Google
    implementation(libs.androidx.credentials)
    implementation(libs.googleid)

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    // Hilt WorkManager integration
    implementation("androidx.hilt:hilt-work:1.2.0")
    ksp("androidx.hilt:hilt-compiler:1.2.0")


    // Зависимости для читалки
    // EPUB
    implementation("nl.siegmann.epublib:epublib-core:3.1") // Оставляем 3.1 для стабильности

    // PDF
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    implementation("org.jsoup:jsoup:1.18.1")

    implementation("com.anggrayudi:storage:2.0.0")


    implementation("com.yandex.android:mobileads:7.14.1")


    // Open source libraries
    implementation("com.mikepenz:aboutlibraries-core:11.4.0")
    implementation("com.mikepenz:aboutlibraries-compose-m3:11.4.0")

    implementation("com.google.accompanist:accompanist-pager:0.32.0")

    // HTML парсинг для форматирования текста
    implementation("org.jsoup:jsoup:1.18.1")
    // Глобальное исключение для xmlpull
    configurations.all {
        exclude(group = "xmlpull", module = "xmlpull")
    }
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")


    // Markdown
    implementation("org.commonmark:commonmark:0.24.0")

    // Для работы с потоками и корутинами
    implementation(libs.kotlinx.coroutines.android)
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
}

