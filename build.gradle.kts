plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.aboutlibraries.android) apply false
    base
}

if (tasks.findByName("prepareKotlinBuildScriptModel") == null) {
    tasks.register("prepareKotlinBuildScriptModel") {}
}

subprojects {
    if (tasks.findByName("prepareKotlinBuildScriptModel") == null) {
        tasks.register("prepareKotlinBuildScriptModel") {}
    }
}

subprojects {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions {
            if (project.findProperty("enableComposeCompilerReports") == "true") {
                arrayOf("reports", "metrics").forEach {
                    freeCompilerArgs.add("-P")
                    freeCompilerArgs.add(
                        "plugin:androidx.compose.compiler.plugins.kotlin:${it}Destination=${project.layout.buildDirectory}/compose_metrics",
                    )
                }
            }
        }
    }
}

// Force Gradle to fetch fresh SNAPSHOTs instead of turning off the build cache
subprojects {
    configurations.configureEach {
        resolutionStrategy {
            cacheChangingModulesFor(0, "seconds")
        }
    }
}

// Apply local TTML color patch to the lyrics submodule (fork CI build).
run {
    val patch = file("patches/lyrics-ttml-color.patch")
    val lyricsDir = file("lyrics")
    if (patch.exists() && lyricsDir.exists()) {
        val check = ProcessBuilder("git", "-C", lyricsDir.absolutePath, "apply", "--check", patch.absolutePath)
            .redirectErrorStream(true).start()
        if (check.waitFor() == 0) {
            ProcessBuilder("git", "-C", lyricsDir.absolutePath, "apply", patch.absolutePath)
                .redirectErrorStream(true).start().waitFor()
        }
    }
}

// CI trigger
