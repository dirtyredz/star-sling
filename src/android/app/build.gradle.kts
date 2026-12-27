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

val origins = mapOf(
    "debug" to scoreBase,
    "release" to scoreBase.takeIf { it == productionOrigin }.orEmpty(),
    "staging" to if (fixture) "" else stagingOrigin
)

fun googleClientId(variant: String, origin: String): String {
    val variable = when (origin) {
        productionOrigin -> "STAR_SLING_GOOGLE_WEB_CLIENT_ID"
        stagingOrigin -> "STAR_SLING_STAGING_GOOGLE_WEB_CLIENT_ID"
        else -> null
    }
    val configured = variable?.let { providers.environmentVariable(it).orNull }
        ?: providers.gradleProperty("stagingGoogleWebClientId").orNull.takeIf { variant == "staging" && !fixture }
    val fallback = if (variant == "debug" && fixture) providers.gradleProperty("debugGoogleWebClientId").orNull else null
    return (configured ?: fallback).orEmpty().trim().also {
        require(it.isEmpty() || it.matches(Regex("[A-Za-z0-9_-]+[.]apps[.]googleusercontent[.]com")))
    }
}
// The isolated staging key lives outside Git, see scripts/android/staging-signer.ps1.
val stagingSignerPath = providers.gradleProperty("stagingSigningProperties").orNull
val stagingSignerFile = stagingSignerPath?.let { rootProject.file(it) }?.takeIf { it.isFile }
val stagingSigner = stagingSignerFile?.let { file -> Properties().apply { file.inputStream().use { load(it) } } }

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
    signingConfigs {
        if (stagingSigner != null) {
            create("staging") {
                storeFile = stagingSignerFile!!.resolveSibling(stagingSigner.getProperty("storeFile"))
                storePassword = stagingSigner.getProperty("storePassword")
                keyAlias = stagingSigner.getProperty("keyAlias")
                keyPassword = stagingSigner.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        create("staging") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".staging"
            matchingFallbacks += "debug"
            signingConfigs.findByName("staging")?.let { signingConfig = it }
        }
    }
    for ((variant, origin) in origins) {
        val clientId = googleClientId(variant, origin)
        buildTypes.getByName(variant) {
            buildConfigField("String", "SCORE_BASE", "\"$origin\"")
            buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$clientId\"")
        }
        val provider = if (clientId.isBlank()) "noGoogle" else "google"
        sourceSets.getByName(variant).java.srcDir("src/$provider/kotlin")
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

// ANU always signs staging with the isolated key, and a Google sign-in build must never carry the debug key.
val onAnu = providers.environmentVariable("COMPUTERNAME").orNull.equals("ANU", ignoreCase = true)
if (stagingSigner == null && (onAnu || googleClientId("staging", origins.getValue("staging")).isNotBlank())) {
    val requireStagingSigner by tasks.registering {
        doLast {
            throw GradleException(
                "Staging signer not found. Build on ANU, or set -PstagingSigningProperties to the file " +
                    "made by scripts/android/staging-signer.ps1. ANU and Google sign-in builds cannot use the debug key."
            )
        }
    }
    tasks.matching { it.name == "packageStaging" }.configureEach { dependsOn(requireStagingSigner) }
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":game-services"))
    for ((variant, origin) in origins) {
        if (googleClientId(variant, origin).isNotBlank()) {
            add("${variant}Implementation", libs.androidx.credentials.core)
            add("${variant}Implementation", libs.androidx.credentials.play)
            add("${variant}Implementation", libs.googleid)
        }
    }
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
