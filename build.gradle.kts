plugins {
    id("com.android.application") version "9.5.3" apply false
}

tasks.register("clean", Delete::class) {
    delete(layout.buildDirectory)
}
