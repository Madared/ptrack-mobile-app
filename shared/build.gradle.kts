import org.gradle.api.tasks.testing.Test
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.android.library")
}

kotlin {
    jvm()

    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        // commonMain needs no explicit kotlin-stdlib dependency (added by the Kotlin plugin)
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
            // Ktor client without an engine (STYLE §1): callers inject the platform engine; the
            // mock demo/route is served by the multiplatform MockEngine behind the same facade.
            // core is `api` because HttpPtrackApi/factory expose HttpClient/engine types.
            api("io.ktor:ktor-client-core:2.3.12")
            implementation("io.ktor:ktor-client-content-negotiation:2.3.12")
            implementation("io.ktor:ktor-serialization-kotlinx-json:2.3.12")
            implementation("io.ktor:ktor-client-mock:2.3.12")
        }
        jvmTest.dependencies {
            implementation(kotlin("test"))
            implementation("io.ktor:ktor-client-cio:2.3.12") // JVM engine: unreachable-host failure path
        }
    }
}

/*
 * Live conformance suite (README: "Live conformance suite"). The live classes compile with
 * jvmTest (no second source set, no duplicated fixtures) and are separated by JUnit4 category:
 * the NFR-13 gate (`jvmTest`) excludes them so it stays offline and deterministic, and
 * `:shared:liveTest` runs them alone against a running ptrack-backend. Every test in the
 * category skips — never fails — when the backend is unreachable, so the task is CI-safe.
 */
val liveCategory = "net.ptrack.shared.api.LiveBackend"

tasks.named<Test>("jvmTest") {
    useJUnit { excludeCategories(liveCategory) }
}

tasks.register<Test>("liveTest") {
    group = "verification"
    description = "Contract conformance against the live backend at ApiConfig.DEV_BASE_URL"
    val jvmTestTask = tasks.named<Test>("jvmTest")
    dependsOn(jvmTestTask)
    testClassesDirs = jvmTestTask.get().testClassesDirs
    classpath = jvmTestTask.get().classpath
    useJUnit { includeCategories(liveCategory) }
    // `-PliveBaseUrl=<url>` points the suite elsewhere (CI uses it to prove the skip path).
    providers.gradleProperty("liveBaseUrl").orNull?.let { systemProperty("ptrack.live.baseUrl", it) }
}

android {
    namespace = "net.ptrack.shared"
    compileSdk = 35
    // The Android variant does not inherit commonMain resources; point the AGP main
    // source set at them so the i18n JSONs ship inside the AAR (AD-10, one per locale).
    sourceSets.getByName("main") {
        resources.srcDir("src/commonMain/resources")
    }
    defaultConfig {
        minSdk = 24
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
