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

import com.davils.kiro.application.gradle.ApplicationExtension
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.attributes.Bundling
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.LibraryElements
import org.gradle.api.attributes.Usage
import org.gradle.api.file.FileCollection
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.jvm.toolchain.JavaLauncher
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

private const val GENERATE: String = "kiroTranslationsGenerate"

private const val CHECK: String = "kiroTranslationsCheck"

private const val REVIEW: String = "kiroTranslationsReview"

private const val SCOPE: String = "kiroTranslationCompiler"

private const val CLASSPATH: String = "kiroTranslationCompilerClasspath"

private const val MULTIPLATFORM: String = "org.jetbrains.kotlin.multiplatform"

private const val KOTLIN_JVM: String = "org.jetbrains.kotlin.jvm"

internal class TranslationWiring(
    private val project: Project,
    private val extension: ApplicationExtension,
    private val spec: TranslationSpec,
) {
    private val compiler: Provider<out Configuration> = compilerClasspath()

    fun wire() {
        val generate = project.tasks.register(GENERATE, GenerateTranslations::class.java) { task ->
            configure(task = task, report = "report")
            task.sources.set(project.layout.buildDirectory.dir("generated/kiro/translations/kotlin"))
            task.resources.set(project.layout.buildDirectory.dir("generated/kiro/translations/resources"))
        }
        val check = project.tasks.register(CHECK, CheckTranslations::class.java) { task ->
            configure(task = task, report = "check")
        }
        project.tasks.register(REVIEW, ReviewTranslations::class.java) { task ->
            configure(task = task, report = "review")
        }
        project.pluginManager.withPlugin("base") {
            project.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) { task -> task.dependsOn(check) }
        }
        project.pluginManager.withPlugin(MULTIPLATFORM) { multiplatform(generate) }
        project.pluginManager.withPlugin(KOTLIN_JVM) { jvm(generate) }
    }

    private fun multiplatform(generate: TaskProvider<GenerateTranslations>) {
        spec.directory.convention(project.layout.projectDirectory.dir("src/commonMain/translations"))
        val kotlin = project.extensions.getByType(KotlinMultiplatformExtension::class.java)
        kotlin.sourceSets.named("commonMain") { set ->
            set.kotlin.srcDir(generate.flatMap(GenerateTranslations::sources))
            set.resources.srcDir(generate.flatMap(GenerateTranslations::resources))
        }
        runtime("commonMainApi")
    }

    private fun jvm(generate: TaskProvider<GenerateTranslations>) {
        spec.directory.convention(project.layout.projectDirectory.dir("src/main/translations"))
        val kotlin = project.extensions.getByType(KotlinJvmProjectExtension::class.java)
        kotlin.sourceSets.named("main") { set ->
            set.kotlin.srcDir(generate.flatMap(GenerateTranslations::sources))
            set.resources.srcDir(generate.flatMap(GenerateTranslations::resources))
        }
        runtime("api")
        runtime("implementation")
    }

    private fun runtime(name: String) {
        val matching = project.configurations.matching { configuration -> configuration.name == name }
        matching.configureEach { configuration ->
            val notations = spec.runtime.zip(extension.version) { isAdded, version ->
                listOf("com.davils:kiro-translation-core:$version").filter { isAdded }
            }
            configuration.dependencies.addAllLater(
                notations.map { found -> found.map { notation -> project.dependencies.create(notation) } },
            )
        }
    }

    private fun configure(task: TranslationTask, report: String) {
        val reports = project.layout.buildDirectory.dir("reports/kiro/translations")
        task.directory.set(spec.directory)
        task.translations.from(spec.directory)
        task.compilerClasspath.from(chosenClasspath())
        task.launcher.convention(launcher())
        task.packageName.set(spec.packageName)
        task.source.set(spec.source)
        task.languages.set(project.provider { spec.languages.map(::described) })
        task.displayNames.set(project.provider { namesOf(spec.languages) })
        task.bundles.set(spec.bundles)
        task.languagesName.set(spec.languagesName)
        task.visibility.set(spec.visibility)
        task.outdated.set(spec.outdated)
        task.compilerVersion.set(extension.version)
        task.report.set(reports.map { folder -> folder.file("$report.json") })
        task.sarif.set(reports.map { folder -> folder.file("$report.sarif") })
    }

    private fun described(language: LanguageSpec): String {
        val kind = "dialect".takeIf { language.dialect.get() } ?: "language"
        val state = "draft".takeIf { language.draft.get() } ?: "final"
        return listOf(language.name, language.fallback.getOrElse(""), kind, state).joinToString("|")
    }

    private fun namesOf(languages: Iterable<LanguageSpec>): Map<String, String> {
        val named = languages.filter { language -> language.displayName.isPresent }
        return named.associate { language -> language.name to language.displayName.get() }
    }

    private fun chosenClasspath(): FileCollection {
        val chosen = spec.compilerClasspath
        return chosen.takeIf { classpath -> classpath.from.isNotEmpty() } ?: compiler.get()
    }

    private fun compilerClasspath(): Provider<out Configuration> {
        val scope = project.configurations.dependencyScope(SCOPE) { configuration ->
            val notation = extension.version.map { version -> "com.davils:kiro-translation-compiler:$version" }
            configuration.dependencies.addLater(notation.map { found -> project.dependencies.create(found) })
        }
        return project.configurations.resolvable(CLASSPATH) { configuration ->
            configuration.extendsFrom(scope.get())
            configuration.attributes { attributes ->
                val objects = project.objects
                val usage = objects.named(Usage::class.java, Usage.JAVA_RUNTIME)
                val category = objects.named(Category::class.java, Category.LIBRARY)
                val jar = objects.named(LibraryElements::class.java, LibraryElements.JAR)
                val bundling = objects.named(Bundling::class.java, Bundling.EXTERNAL)
                attributes.attribute(Usage.USAGE_ATTRIBUTE, usage)
                attributes.attribute(Category.CATEGORY_ATTRIBUTE, category)
                attributes.attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, jar)
                attributes.attribute(Bundling.BUNDLING_ATTRIBUTE, bundling)
            }
        }
    }

    private fun launcher(): Provider<JavaLauncher> {
        val java = project.extensions.findByType(JavaPluginExtension::class.java) ?: return project.provider { null }
        val toolchains = project.extensions.getByType(JavaToolchainService::class.java)
        return toolchains.launcherFor(java.toolchain)
    }
}
