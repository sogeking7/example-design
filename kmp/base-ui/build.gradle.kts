import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.maven.publish)
}

kotlin {
    explicitApi()

    android {
        namespace = "io.baseui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
        // Inter, in res/font.
        androidResources { enable = true }
    }
    iosArm64()
    iosSimulatorArm64()
    jvm {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }

    applyDefaultHierarchyTemplate()

    sourceSets {
        // Compose draws with Skia on every target but Android.
        val skikoMain by creating { dependsOn(commonMain.get()) }
        iosMain { dependsOn(skikoMain) }
        jvmMain { dependsOn(skikoMain) }
        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.foundation)
            api(libs.compose.ui)
            api(libs.kotlinx.datetime)
            api(libs.compose.animation)
            // The back gesture with its progress, on Android and iOS alike.
            implementation(libs.navigationevent.compose)
            // LocalLifecycleOwner, to pause the hidden pages of FloatingTabsPager.
            implementation(libs.lifecycle.runtime.compose)
            // Every Material Symbol at weight 400, for apps that need an icon BaseIcons does not have.
            api(libs.material.symbols.outlined)
            api(libs.material.symbols.outlined.filled)
            // The style of BaseIcons until 2026-12-15. Apps may still draw from it.
            api(libs.material.symbols.rounded)
            api(libs.material.symbols.rounded.filled)
        }
        androidMain.dependencies {
            // Only the bridge to the ripple of Android. No Material component comes with it.
            implementation(libs.compose.material.ripple)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
        }
        jvmTest.dependencies {
            implementation(compose.desktop.currentOs)
        }
    }
}

mavenPublishing {
    pom {
        name = "Base UI for Compose Multiplatform"
        description = "The Base design system as Compose Multiplatform components for Android and iOS."
        licenses {
            license {
                name = "MIT"
                url = "https://opensource.org/license/mit"
            }
        }
    }
}
