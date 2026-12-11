import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// 正式签名密钥库与口令位于仓库根 signing/（已 .gitignore 排除）。
// 文件存在时才启用 release 签名，缺失时 release 走未签名构建，不阻塞开发。
val signingPropsFile = rootProject.file("../signing/keystore.properties")
val signingProps = Properties().apply {
    if (signingPropsFile.exists()) {
        signingPropsFile.inputStream().use { load(it) }
    }
}

val speechDeps = rootProject.file("speech-deps")
val sherpaAar = speechDeps.resolve("sherpa-onnx-static-link-onnxruntime-2.0.3.aar")
val speechAssets = speechDeps.resolve("assets")

android {
    namespace = "com.zhanglv.expense"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.zhanglv.expense"
        minSdk = 26
        targetSdk = 34
        versionCode = 34
        versionName = "1.18.0"
    }

    sourceSets.getByName("main").assets.srcDir(speechAssets)
    packaging.jniLibs.useLegacyPackaging = true

    signingConfigs {
        if (signingPropsFile.exists()) {
            create("release") {
                storeFile = rootProject.file("../signing/zhanglv-release.jks")
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias") ?: "zhanglv"
                keyPassword = signingProps.getProperty("keyPassword")
                // 与 Qt 版 1.0.x 交付包一致：v2 + v3 方案
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// 导出 Room schema，供后续版本写迁移脚本时比对
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

tasks.named("preBuild").configure {
    doFirst {
        val required = listOf(
            sherpaAar,
            speechAssets.resolve("sensevoice/model.int8.onnx"),
            speechAssets.resolve("sensevoice/tokens.txt")
        )
        check(required.all { it.isFile && it.length() > 0 }) {
            "缺少离线语音依赖，请从仓库根目录运行 scripts/prepare-sensevoice.ps1"
        }
    }
}

dependencies {
    implementation(files(sherpaAar))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit)
    testImplementation("org.json:json:20231013")
}
