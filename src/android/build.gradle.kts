plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

tasks.register("fastCheck") {
    dependsOn(":app:checkReleaseOrigin")
    dependsOn(":app:compileDebugKotlin", ":app:lintDebug", ":app:testDebugUnitTest")
}
