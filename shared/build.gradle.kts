plugins {
    alias(libs.plugins.kotlin.multiplatform)
}

kotlin {
    // JVM first: the domain logic is tested here with no Android SDK needed.
    // The Android target is added in the next step, with the app module.
    jvm()
    jvmToolchain(17)

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
