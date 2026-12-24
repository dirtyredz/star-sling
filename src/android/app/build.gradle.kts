import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appVersion = Properties().apply { file("version.properties").inputStream().use { load(it) } }

val fixture = providers.gradleProperty("fixtureMode").orNull.toBoolean()
fun injected(name: String) = if (fixture) "" else providers.environmentVariable(name).orNull.orEmpty()
val scoreBase = injected("STAR_SLING_API_BASE").trimEnd('/')
val scoreKey = injected("STAR_SLING_KEY")
val connected = scoreBase.isNotEmpty() && scoreKey.isNotEmpty()
if (connected) {
    require(scoreBase.matches(Regex("https://[A-Za-z0-9.-]+(:[0-9]+)?")))
    require(scoreKey.matches(Regex("[!-~]{1,500}")))
}
if (providers.gradleProperty("unsignedRelease").orNull.toBoolean()) {
    require(connected) { "Missing release score configuration" }
}
fun literal(value: String) = if (!connected) "\"\"" else
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

android {
    namespace = "com.dirtyredz.starsling"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.dirtyredz.starsling"
        buildConfigField("String", "SCORE_BASE", literal(scoreBase))
        buildConfigField("String", "SCORE_KEY", literal(scoreKey))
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
    testImplementation(libs.junit)
}
