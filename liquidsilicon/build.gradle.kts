import org.gradle.plugins.signing.SigningExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.maven.publish)
}

kotlin {
    explicitApi()

    android {
        namespace = "io.github.omkardharmesh.liquidsilicon"
        minSdk = 24
        compileSdk = 37
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }

    iosArm64()
    iosSimulatorArm64()

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.graphics)
        }

        val skikoMain = create("skikoMain") {
            dependsOn(commonMain.get())
        }
        getByName("desktopMain").dependsOn(skikoMain)
        iosMain.get().dependsOn(skikoMain)

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

// Publishes to Maven Central. The plugin reads coordinates from GROUP / POM_ARTIFACT_ID / VERSION_NAME in
// gradle.properties; credentials and signing keys live in ~/.gradle/gradle.properties (see README).
mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    pom {
        name.set("LiquidSilicon")
        description.set("iOS-style Liquid Glass for Compose Multiplatform (Android, iOS, desktop)")
        inceptionYear.set("2026")
        url.set("https://github.com/omkardharmesh/LiquidSilicon")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("omkardharmesh")
                name.set("omkardharmesh")
                url.set("https://github.com/omkardharmesh")
            }
        }
        scm {
            url.set("https://github.com/omkardharmesh/LiquidSilicon")
            connection.set("scm:git:git://github.com/omkardharmesh/LiquidSilicon.git")
            developerConnection.set("scm:git:ssh://git@github.com/omkardharmesh/LiquidSilicon.git")
        }
    }
}

// Sign with the local `gpg` binary (gpg-agent / pinentry) when signing.gnupg.keyName is set in
// ~/.gradle/gradle.properties. Otherwise the plugin's signingInMemoryKey* properties are used (CI).
if (providers.gradleProperty("signing.gnupg.keyName").isPresent) {
    plugins.withId("signing") {
        the<SigningExtension>().useGpgCmd()
    }
}
