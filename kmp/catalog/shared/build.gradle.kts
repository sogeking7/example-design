import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.android.kmp.library)
}

kotlin {
    android {
        namespace = "io.baseui.catalog"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions { jvmTarget.set(JvmTarget.JVM_11) }
    }
    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "Catalog"
            isStatic = true
        }
    }
    jvm { compilerOptions { jvmTarget.set(JvmTarget.JVM_11) } }

    sourceSets {
        commonMain.dependencies {
            api(project(":base-ui"))
            implementation(libs.compose.ui.backhandler)
            // WithoutBack in InputDemos.kt: a menu held open for the picture gets a back dispatcher of its own.
            implementation(libs.navigationevent.compose)
        }
        jvmMain.dependencies { implementation(compose.desktop.currentOs) }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.compose.ui.test)
        }
        // tools/check_docs.py compiles the samples of the guides here.
        providers.gradleProperty("docSamples").orNull?.let { samples -> jvmTest { kotlin.srcDir(samples) } }
    }
}

// Films presses only when asked, see PressFilm.
tasks.withType<Test>().configureEach {
    failOnNoDiscoveredTests = false
    maxHeapSize = "3g"
    listOf("film", "filmPages", "filmDark").forEach { name -> providers.gradleProperty(name).orNull?.let { systemProperty(name, it) } }
}

// Renders every demo in light and dark: ./gradlew :catalog:shared:screenshots
val jvmJar = tasks.named("jvmJar")
tasks.register<JavaExec>("screenshots") {
    group = "verification"
    description = "Renders every catalog page to build/screenshots."
    dependsOn(jvmJar)
    mainClass = "io.baseui.catalog.ScreenshotsKt"
    classpath(jvmJar, configurations.named("jvmRuntimeClasspath"))
    args(layout.buildDirectory.dir("screenshots").get().asFile.path)
}
