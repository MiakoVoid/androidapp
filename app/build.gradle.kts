plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.greenfinance"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.greenfinance"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        dataBinding = true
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    tasks.withType<JavaCompile> {
        options.compilerArgs.addAll(listOf("-Xlint:deprecation", "-Xlint:unchecked"))
    }

    // 添加注解处理器配置
    configurations {
        create("lombok")
    }
}

dependencies {
    // Android基础库
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Lifecycle组件
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)

    // 网络请求相关
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // 安全存储
    implementation(libs.security.crypto)

    // 图片加载
    implementation(libs.glide)
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation(libs.navigation.runtime.android)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // Lombok
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)
    "lombok"("org.projectlombok:lombok:1.18.30")

    // 测试依赖
    testImplementation(libs.junit)
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation("androidx.test:rules:1.5.0")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.5.1")
    androidTestImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")

    // ML Kit Text Recognition
    implementation(libs.mlkit.text.recognition)
    implementation(libs.mlkit.text.recognition.chinese)

    // MPAndroidChart
    implementation(libs.mpandroidchart)

    // Flexbox Layout
    implementation(libs.flexbox)

    // Room
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // Swipe refresh
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // ViewPager2
    implementation("androidx.viewpager2:viewpager2:1.0.0")
}
