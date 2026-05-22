// Top-level build file
plugins {
    id("com.android.application") version "9.0.0-rc01" apply false
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}