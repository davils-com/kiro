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

@file:Suppress("UnstableApiUsage")

import com.davils.kreate.jni.JniTaskNames
import org.gradle.api.component.AdhocComponentWithVariants

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("kiro.base")
}

val loaderPackage: String = "$group.$name.jni".lowercase().replace("-", "")

val nativeProject: Provider<Directory> = provider { layout.projectDirectory.dir("jni/${name.replace("-", "_")}") }

val nativePlatforms: List<String> = listOf(
    "linux-x86_64",
    "linux-aarch64",
    "macos-x86_64",
    "macos-aarch64",
    "windows-x86_64",
    "windows-aarch64",
)

kreate {
    platform {
        jvm {
            jni {
                enabled = true
                buildType = "Release"
                generator = "Ninja"
                externalSources.from(fileTree(nativeProject) { include("cmake/**", "**/.clang-tidy") })

                packaging {
                    enabled = true
                    generateLoader = true
                    digestManifest = true

                    publishing {
                        enabled = true
                        platforms = nativePlatforms
                    }
                }
            }
        }
    }

    project {
        coverage {
            filters {
                excludes {
                    packages.add(loaderPackage)
                }
            }
        }

        apiValidation {
            ignoredPackages.add(loaderPackage)
        }
    }
}

tasks.named { name -> name == JniTaskNames.INITIALIZE }.configureEach {
    enabled = false
}

val nativeLibraries: NamedDomainObjectProvider<DependencyScopeConfiguration> =
    configurations.dependencyScope("nativeLibraries") {
        description = "The native parts of every platform, which an application receives at runtime."
    }

nativePlatforms.forEach { platform ->
    val coordinates = provider { "${project.group}:${project.name}-$platform:${project.version}" }
    dependencies.addProvider(nativeLibraries.name, coordinates)
}

val runtimeElements: NamedDomainObjectProvider<Configuration> = configurations.named("runtimeElements")

val publishedRuntimeElements: NamedDomainObjectProvider<Configuration> =
    configurations.register("publishedRuntimeElements") {
        description = "What an application outside of this build receives at runtime: the module and its native parts."
        isCanBeConsumed = false
        isCanBeResolved = false
        extendsFrom(configurations["implementation"], configurations["runtimeOnly"], nativeLibraries.get())
        attributes.addAllLater(runtimeElements.get().attributes)
        outgoing.artifact(tasks.named("jar"))
    }

components.named<AdhocComponentWithVariants>("java") {
    withVariantsFromConfiguration(runtimeElements.get()) { skip() }
    addVariantsFromConfiguration(publishedRuntimeElements.get()) { mapToMavenScope("runtime") }
}
