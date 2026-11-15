import com.vanniktech.maven.publish.AndroidSingleVariantLibrary
import com.vanniktech.maven.publish.MavenPublishBaseExtension
import com.vanniktech.maven.publish.SonatypeHost

plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.vanniktech.publish) apply false
}

val libVersion = providers.gradleProperty("VERSION_NAME").get()
val libGroup = providers.gradleProperty("GROUP").get()

val descriptions = mapOf(
    "recomposition-lens" to "Recomposition Lens: live on-device heatmap of Jetpack Compose recompositions.",
    "recomposition-lens-noop" to "Recomposition Lens: release no-op artifact with the same API and empty implementations.",
    "recomposition-lens-test" to "Recomposition Lens: JUnit rule to assert recomposition budgets in UI tests.",
)

subprojects {
    plugins.withId("com.vanniktech.maven.publish") {
        val artifactId = project.name
        val emptyJavadocJar = tasks.register<Jar>("emptyJavadocJar") {
            archiveClassifier.set("javadoc")
        }
        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach { artifact(emptyJavadocJar) }
        }
        extensions.configure<MavenPublishBaseExtension> {
            publishToMavenCentral(SonatypeHost.CENTRAL_PORTAL)
            configure(AndroidSingleVariantLibrary(variant = "release", sourcesJar = true, publishJavadocJar = false))
            if (providers.gradleProperty("signingInMemoryKey").isPresent) signAllPublications()
            coordinates(libGroup, artifactId, libVersion)
            pom {
                name.set(artifactId)
                description.set(descriptions.getValue(artifactId))
                inceptionYear.set("2026")
                url.set("https://github.com/droidnest/recomposition-lens")
                licenses {
                    license {
                        name.set("Apache-2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0")
                        distribution.set("repo")
                    }
                }
                developers {
                    developer {
                        id.set("droidnest")
                        name.set("droidnest")
                        url.set("https://github.com/droidnest")
                    }
                }
                scm {
                    url.set("https://github.com/droidnest/recomposition-lens")
                    connection.set("scm:git:https://github.com/droidnest/recomposition-lens.git")
                    developerConnection.set("scm:git:ssh://git@github.com/droidnest/recomposition-lens.git")
                }
            }
        }
    }
}

// ── Public API dump ───────────────────────────────────────────────────────────
// BCV and KGP's abiValidation don't support AGP 9's built-in Kotlin yet, so the API is dumped
// with `javap -public` over the release classes of the public package. Every implementation
// class lives in the `.internal` sub-package, which is excluded.
//   ./gradlew apiDump    rewrites <module>/api/<module>.api
//   ./gradlew apiCheck   fails if the API changed without a dump, or if lens and noop differ
val apiModules = listOf("recomposition-lens", "recomposition-lens-noop")
val publicPackage = "io/droidnest/recompositionlens"

fun Project.renderPublicApi(): String {
    val classesRoot = layout.buildDirectory
        .dir("intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes/$publicPackage")
        .get().asFile
    val classFiles = classesRoot.listFiles { file -> file.isFile && file.extension == "class" }
        .orEmpty().sortedBy { it.name }
    check(classFiles.isNotEmpty()) { "No compiled classes in $classesRoot" }
    val javac = extensions.getByType<JavaToolchainService>()
        .compilerFor { languageVersion.set(JavaLanguageVersion.of(17)) }
        .get().executablePath.asFile
    val javap = javac.resolveSibling("javap").absolutePath
    val process = ProcessBuilder(listOf(javap, "-public") + classFiles.map { it.absolutePath })
        .redirectErrorStream(true)
        .start()
    val output = process.inputStream.bufferedReader().readText()
    check(process.waitFor() == 0) { "javap failed:\n$output" }
    return output.lineSequence()
        .filterNot { it.startsWith("Compiled from") || it.isBlank() }
        .joinToString("\n", postfix = "\n")
}

configure(subprojects.filter { it.name in apiModules }) {
    val apiFile = layout.projectDirectory.file("api/$name.api")
    val releaseClasses = layout.buildDirectory.dir("intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes")
    tasks.register("apiDump") {
        group = "verification"
        description = "Writes the public API of $name to api/$name.api."
        dependsOn("compileReleaseKotlin")
        inputs.dir(releaseClasses)
        outputs.file(apiFile)
        doLast {
            apiFile.asFile.parentFile.mkdirs()
            apiFile.asFile.writeText(project.renderPublicApi())
        }
    }
    tasks.register("apiCheck") {
        group = "verification"
        description = "Fails if the public API of $name differs from api/$name.api."
        dependsOn("compileReleaseKotlin")
        mustRunAfter(apiModules.map { ":$it:apiDump" })
        doLast {
            val expected = apiFile.asFile.takeIf { it.exists() }?.readText()
                ?: throw GradleException("Missing ${apiFile.asFile}. Run ./gradlew apiDump.")
            if (project.renderPublicApi() != expected) {
                throw GradleException("Public API of ${project.name} changed. Review it and run ./gradlew apiDump.")
            }
        }
    }
    tasks.matching { it.name == "check" }.configureEach { dependsOn("apiCheck") }
}

// The noop artifact is a drop-in replacement: its public API must match the real one exactly.
val verifyNoopApiParity by tasks.registering {
    group = "verification"
    description = "Fails if recomposition-lens and recomposition-lens-noop expose different public APIs."
    val real = layout.projectDirectory.file("recomposition-lens/api/recomposition-lens.api")
    val noop = layout.projectDirectory.file("recomposition-lens-noop/api/recomposition-lens-noop.api")
    doLast {
        val realLines = real.asFile.readLines()
        val noopLines = noop.asFile.readLines()
        if (realLines != noopLines) {
            throw GradleException(
                buildString {
                    appendLine("Public API mismatch between recomposition-lens and recomposition-lens-noop.")
                    (realLines - noopLines.toSet()).forEach { appendLine("  only in lens: $it") }
                    (noopLines - realLines.toSet()).forEach { appendLine("  only in noop: $it") }
                },
            )
        }
    }
}

subprojects {
    tasks.matching { it.name == "apiCheck" }.configureEach { finalizedBy(verifyNoopApiParity) }
    tasks.matching { it.name == "apiDump" }.configureEach { verifyNoopApiParity.configure { mustRunAfter(this@configureEach) } }
}
