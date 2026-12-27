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


import org.gradle.api.attributes.java.TargetJvmEnvironment
import org.gradle.api.attributes.plugin.GradlePluginApiVersion
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.jetbrains.kotlin.gradle.targets.js.KotlinWasmTargetAttribute

plugins {
    id("kiro.gradle-plugin")
}

kreate {
    project {
        description = "The Gradle plugin for applications on Kiro, which turns translations in YAML into typed Kotlin."
    }
}

gradlePlugin {
    website = "https://github.com/davils-com/kiro"
    vcsUrl = "https://github.com/davils-com/kiro"
    plugins {
        register("application") {
            id = "com.davils.kiro.application"
            displayName = "Kiro"
            description = "Builds applications on Kiro: compiles translations in YAML to typed Kotlin."
            implementationClass = "com.davils.kiro.application.gradle.ApplicationPlugin"
            tags = listOf("kotlin", "compose", "multiplatform", "translation", "localization", "davils")
        }
    }
}

dependencies {
    compileOnly(libs.kotlin.gradle.plugin)

    constraints {
        implementation(libs.jetbrains.annotations)
    }
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(libs.katalog.files.get()))
    dependencies.add(project.dependencies.gradleApi())
    dependencies.add(project.dependencies.gradleTestKit())
    dependencies.add(project.dependencies.create(libs.kotlinx.serialization.json.get()))
    dependencies.add(project.dependencies.create(libs.kotlin.gradle.plugin.get()))
}

fun classpathOf(
    name: String,
    notation: Any,
    configure: AttributeContainer.() -> Unit,
): NamedDomainObjectProvider<ResolvableConfiguration> {
    val scope = configurations.dependencyScope("${name}Dependencies") {
        dependencies.add(project.dependencies.create(notation))
    }
    return configurations.resolvable(name) {
        extendsFrom(scope.get())
        attributes {
            attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
            configure()
        }
    }
}

fun AttributeContainer.jvm() {
    attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
    attribute(TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE, objects.named("standard-jvm"))
    attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
    attribute(GradlePluginApiVersion.GRADLE_PLUGIN_API_VERSION_ATTRIBUTE, objects.named(gradle.gradleVersion))
}

fun AttributeContainer.wasm() {
    attribute(Usage.USAGE_ATTRIBUTE, objects.named("kotlin-runtime"))
    attribute(TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE, objects.named("non-jvm"))
    attribute(KotlinPlatformType.attribute, KotlinPlatformType.wasm)
    attribute(KotlinWasmTargetAttribute.wasmTargetAttribute, KotlinWasmTargetAttribute.js)
}

val translation: Any = project(":kiro-translation:kiro-translation-core")
val compiler: Any = project(":kiro-translation:kiro-translation-compiler")
val pluginsUnderTest = classpathOf(name = "functionalTestPlugins", libs.kotlin.gradle.plugin.get()) { jvm() }
val compilerUnderTest = classpathOf(name = "functionalTestCompiler", compiler) { jvm() }
val jvmRuntime = classpathOf(name = "functionalTestJvm", translation) { jvm() }
val wasmRuntime = classpathOf(name = "functionalTestWasm", translation) { wasm() }

val classpathsUnderTest: Map<String, FileCollection> = mapOf(
    "kiro.test.plugin" to files(sourceSets.main.map { main -> main.runtimeClasspath }, pluginsUnderTest),
    "kiro.test.compiler" to files(compilerUnderTest),
    "kiro.test.jvm" to files(jvmRuntime),
    "kiro.test.wasm" to files(wasmRuntime),
)

val writeClasspathsUnderTest = tasks.register<WriteProperties>("writeClasspathsUnderTest") {
    destinationFile = layout.buildDirectory.file("kiro-test/classpaths.properties")
    classpathsUnderTest.forEach { (name, classpath) ->
        val path = classpath.elements.map { elements ->
            elements.joinToString(File.pathSeparator) { element -> element.asFile.path }
        }
        inputs.files(classpath).withPropertyName(name).withNormalizer(ClasspathNormalizer::class)
        property(name, path)
    }
}

tasks.withType<Test>().matching { task -> task.name == "unitTest" }.configureEach {
    val classpathsFile = writeClasspathsUnderTest.flatMap { task -> task.destinationFile }
    dependsOn(writeClasspathsUnderTest)
    classpathsUnderTest.forEach { (name, classpath) ->
        inputs.files(classpath).withPropertyName(name).withNormalizer(ClasspathNormalizer::class)
    }
    jvmArgumentProviders.add(
        CommandLineArgumentProvider { listOf("-Dkiro.test.classpaths=${classpathsFile.get().asFile.path}") },
    )
    maxHeapSize = "3g"
}

sourceSets.matching { set -> set.name == "unitTest" }.configureEach {
    resources.srcDir(rootProject.layout.projectDirectory.dir("kiro-translation/kiro-translation-data/src/messageformat/resources"))
}
