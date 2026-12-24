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

package com.davils.kiro.platform.web.drive.internal.linux

internal object HelperBinary {
    private const val NAME: String = "kiro-web-view"
    private const val ALLOWED: String = "kreate.jni.useLibraryPath"

    private val machines: Map<String, String> = mapOf(
        "arm64" to "aarch64",
        "amd64" to "x86_64",
    )

    fun resourceOf(machine: String = System.getProperty("os.arch")): String =
        "/native/linux-${machines[machine] ?: machine}/$NAME"

    fun pathsOf(property: (String) -> String? = System::getProperty): List<String> {
        val written = property("java.library.path").orEmpty()
        val folders = written.split(':')
        val isAllowed = property(ALLOWED).toBoolean()
        val paths = folders.filter(String::isNotEmpty).map { folder -> "$folder/$NAME" }
        return paths.takeIf { isAllowed }.orEmpty()
    }
}
