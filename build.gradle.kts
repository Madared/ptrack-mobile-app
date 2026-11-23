plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.21" apply false
    id("com.android.library") version "8.7.3" apply false
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    // Compose compiler ships with the Kotlin plugin from 2.0 on: same version = aligned toolchain (SPEC AD / design §1.7).
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
