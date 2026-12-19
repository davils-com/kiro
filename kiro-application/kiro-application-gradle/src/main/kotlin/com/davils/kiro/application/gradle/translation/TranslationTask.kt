/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kiro.application.gradle.translation

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.jvm.toolchain.JavaLauncher
import org.gradle.process.ExecOperations
import org.gradle.work.DisableCachingByDefault
import org.gradle.work.NormalizeLineEndings
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Properties
import javax.inject.Inject

private const val MAIN_CLASS: String = "com.davils.kiro.translation.compiler.launch.MainKt"

private const val VERDICT: String = "verdict"

private const val MAXIMUM_HEAP: String = "512m"

/**
 * A task that runs the translation compiler of Kiro in a process of its own and fails with its diagnostics.
 *
 * @since 1.0.0
 */
@DisableCachingByDefault(because = "Only the tasks that extend it know whether their outputs can be cached")
public abstract class TranslationTask : DefaultTask() {
    /**
     * The folder of the bundles.
     *
     * @since 1.0.0
     */
    @get:Internal
    public abstract val directory: DirectoryProperty

    /**
     * Every file below [directory].
     *
     * @since 1.0.0
     */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:NormalizeLineEndings
    @get:IgnoreEmptyDirectories
    public abstract val translations: ConfigurableFileCollection

    /**
     * The class path of the compiler.
     *
     * @since 1.0.0
     */
    @get:Classpath
    public abstract val compilerClasspath: ConfigurableFileCollection

    /**
     * The Java launcher of the compiler, or the one Gradle runs on when absent.
     *
     * @since 1.0.0
     */
    @get:Nested
    @get:Optional
    public abstract val launcher: Property<JavaLauncher>

    /**
     * The package of the generated code.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val packageName: Property<String>

    /**
     * The tag of the source language.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val source: Property<String>

    /**
     * The other languages, each as `tag|fallback|language or dialect|final or draft`.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val languages: ListProperty<String>

    /**
     * The names of the languages that the build names, by their tags.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val displayNames: MapProperty<String, String>

    /**
     * The names of the bundles.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val bundles: ListProperty<String>

    /**
     * The name of the generated value with the languages, or an empty text for none.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val languagesName: Property<String>

    /**
     * Who sees the generated messages.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val visibility: Property<Visibility>

    /**
     * What happens with a translation whose source text changed.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val outdated: Property<OutdatedTranslations>

    /**
     * The version of the compiler.
     *
     * @since 1.0.0
     */
    @get:Input
    public abstract val compilerVersion: Property<String>

    /**
     * The JSON report of the run.
     *
     * @since 1.0.0
     */
    @get:OutputFile
    public abstract val report: RegularFileProperty

    /**
     * The SARIF 2.1.0 log of the diagnostics, for code scanning.
     *
     * @since 1.0.0
     */
    @get:OutputFile
    public abstract val sarif: RegularFileProperty

    /**
     * Starts the process of the compiler.
     *
     * @since 1.0.0
     */
    @get:Inject
    protected abstract val processes: ExecOperations

    init {
        group = GROUP
    }

    internal fun launch(mode: String, sources: File = temporaryDir, resources: File = temporaryDir) {
        val request = temporaryDir.resolve("request.properties")
        val values = requestOf(mode = mode, sources = sources, resources = resources)
        val properties = Properties()
        values.forEach { (name, value) -> properties.setProperty(name, value) }
        request.outputStream().use { stream -> properties.store(stream, null) }
        val errors = ByteArrayOutputStream()
        val result = processes.javaexec { spec ->
            spec.classpath(compilerClasspath)
            spec.mainClass.set(MAIN_CLASS)
            spec.maxHeapSize = MAXIMUM_HEAP
            spec.args(request.path)
            spec.errorOutput = errors
            spec.isIgnoreExitValue = true
            launcher.orNull?.let { chosen -> spec.setExecutable(chosen.executablePath.asFile.path) }
        }
        val text = errors.toString(Charsets.UTF_8).trim()
        if (result.exitValue != 0) throw GradleException("The translation compiler failed:\n$text")
        val verdict = temporaryDir.resolve(VERDICT)
        val isAccepted = verdict.readText().toBooleanStrict()
        if (!isAccepted) throw GradleException("The translations have errors:\n$text")
        if (text.isNotEmpty()) logger.warn(text)
    }

    private fun requestOf(mode: String, sources: File, resources: File): Map<String, String> =
        displayNames.get().mapKeys { (tag, _) -> "name.$tag" } + settingsOf(mode, sources, resources)

    private fun settingsOf(mode: String, sources: File, resources: File): Map<String, String> = mapOf(
        "mode" to mode,
        "version" to compilerVersion.get(),
        "directory" to directory.get().asFile.path,
        "lock" to directory.asFile
            .get()
            .resolve(LOCK)
            .path,
        "package" to packageName.get(),
        "source" to source.get(),
        "languages" to languages.get().joinToString(","),
        "bundles" to bundles.get().joinToString(","),
        "languagesName" to languagesName.get(),
        "public" to "${visibility.get() == Visibility.Public}",
        "outdated" to outdated.get().name,
        "verdict" to temporaryDir.resolve(VERDICT).path,
        "sources" to sources.path,
        "resources" to resources.path,
        "report" to report.get().asFile.path,
        "sarif" to sarif.get().asFile.path,
    )

    internal companion object {
        const val GROUP: String = "kiro"

        const val LOCK: String = "translations.lock"
    }
}
