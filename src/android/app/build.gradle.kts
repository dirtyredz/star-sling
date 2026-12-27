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
val productionOrigin = "https://starsling.dirtyredz.com"
val stagingOrigin = "https://game-services-staging.dirtyredz60.workers.dev"

fun googleClientId(origin: String): String {
    val variable = when (origin) {
        productionOrigin -> "STAR_SLING_GOOGLE_WEB_CLIENT_ID"
        stagingOrigin -> "STAR_SLING_STAGING_GOOGLE_WEB_CLIENT_ID"
        else -> return ""
    }
    return providers.environmentVariable(variable).orNull.orEmpty().trim().also {
        require(it.isEmpty() || it.matches(Regex("[A-Za-z0-9_-]+[.]apps[.]googleusercontent[.]com")))
    }
}
if (scoreBase.isNotEmpty()) require(scoreBase.matches(Regex("https://[A-Za-z0-9.-]+(:[0-9]+)?")))
if (providers.gradleProperty("unsignedRelease").orNull.toBoolean()) {
    require(scoreBase == productionOrigin) { "Release requires the production score origin" }
}
android {
    namespace = "com.dirtyredz.starsling"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.dirtyredz.starsling"
        buildConfigField("String", "SIGNER_SHA256", "\"$signer\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersion.getProperty("versionCode").toInt()
        versionName = appVersion.getProperty("versionName")
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            buildConfigField("String", "SCORE_BASE", "\"$scoreBase\"")
            buildConfigField("String", "GOOGLE_CLIENT_ID", "\"${googleClientId(scoreBase)}\"")
        }
        release {
            val origin = if (scoreBase == productionOrigin) productionOrigin else ""
            buildConfigField("String", "SCORE_BASE", "\"$origin\"")
            buildConfigField("String", "GOOGLE_CLIENT_ID", "\"${googleClientId(origin)}\"")
        }
        create("staging") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".staging"
            matchingFallbacks += "debug"
            val origin = if (fixture) "" else stagingOrigin
            buildConfigField("String", "SCORE_BASE", "\"$origin\"")
            buildConfigField("String", "GOOGLE_CLIENT_ID", "\"${googleClientId(origin)}\"")
        }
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

val checkReleaseOrigin by tasks.registering {
    dependsOn("generateReleaseBuildConfig")
    val config = layout.buildDirectory.file(
        "generated/source/buildConfig/release/com/dirtyredz/starsling/BuildConfig.java"
    )
    inputs.file(config)
    doLast {
        val field = config.get().asFile.readLines().single { " SCORE_BASE =" in it }.trim()
        check(field in listOf("", "https://starsling.dirtyredz.com").map {
            "public static final String SCORE_BASE = \"$it\";"
        }) { "Release may only use the production score service or local storage" }
    }
}
tasks.matching { it.name == "compileReleaseKotlin" }.configureEach { dependsOn(checkReleaseOrigin) }

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":game-services"))
    implementation(libs.androidx.credentials.core)
    implementation(libs.androidx.credentials.play)
    implementation(libs.googleid)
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
