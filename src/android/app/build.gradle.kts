import groovy.json.JsonSlurper
import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appVersion = Properties().apply { file("version.properties").inputStream().use { load(it) } }

val certificate = JsonSlurper().parseText(
    providers.fileContents(rootProject.layout.projectDirectory.file("releases/signing-certificate.json")).asText.get()
) as Map<*, *>
val signer = certificate["certificateSha256"].toString()
require(signer.matches(Regex("[0-9a-f]{64}")))

val fixture = providers.gradleProperty("fixtureMode").orNull.toBoolean()
val scoreBase = if (fixture) "" else providers.environmentVariable("STAR_SLING_API_BASE").orNull.orEmpty().trimEnd('/')
val connected = scoreBase.isNotEmpty()
if (connected) require(scoreBase.matches(Regex("https://[A-Za-z0-9.-]+(:[0-9]+)?")))
if (providers.gradleProperty("unsignedRelease").orNull.toBoolean()) {
    require(connected) { "Missing release score configuration" }
}
android {
    namespace = "com.dirtyredz.starsling"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.dirtyredz.starsling"
        buildConfigField("String", "SCORE_BASE", "\"$scoreBase\"")
        buildConfigField("String", "SIGNER_SHA256", "\"$signer\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersion.getProperty("versionCode").toInt()
        versionName = appVersion.getProperty("versionName")
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.test)
    androidTestImplementation(libs.test.runner)
    androidTestImplementation(libs.test.core)
    androidTestImplementation(libs.test.monitor)
    androidTestImplementation(libs.test.idling)
    androidTestImplementation(libs.test.ext.junit)
    testImplementation(libs.junit)
}
