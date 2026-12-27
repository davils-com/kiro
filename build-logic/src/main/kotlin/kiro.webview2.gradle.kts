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

plugins {
    id("kiro.jni")
}

val webview2 = configurations.dependencyScope("webview2")

val webview2Archive = configurations.resolvable("webview2Archive") {
    extendsFrom(webview2.get())
}

val unpacked: Provider<Directory> = layout.buildDirectory.dir("webview2")

val unpackWebview2 = tasks.register<Sync>("unpackWebview2") {
    group = "kiro"
    description = "Unpacks the headers and the loader of the pinned WebView2 package."
    from(webview2Archive.map { archive -> zipTree(archive.singleFile) }) {
        include("build/native/include/*.h", "build/native/*/WebView2LoaderStatic.lib", "LICENSE.txt")
    }
    into(unpacked)
}

tasks.withType<Jar>().named { name -> name.startsWith("kreateJniNativeJarWindows") }.configureEach {
    from(layout.projectDirectory.file("src/main/resources/META-INF/licenses/webview2.txt")) {
        into("META-INF/licenses")
    }
}

val isWindows: Boolean = providers.systemProperty("os.name").get().startsWith("Windows")

if (isWindows) {
    kreate {
        platform {
            jvm {
                jni {
                    libraryIncludePaths.add(unpacked.map { folder -> folder.dir("build/native/include").asFile.path })
                    externalSources.from(unpackWebview2)
                }
            }
        }
    }
}
