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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kore.core.failure.isolated

internal object ProgramPlace {
    private const val RUNTIME: String = "jrt:"
    private val drive: Regex = Regex("""[A-Za-z]:[/\\].*""")

    fun of(name: String, home: String = System.getProperty("java.home")): String? {
        val type = isolated { Class.forName(name, false, ClassLoader.getSystemClassLoader()) }
        val source = type.getOrNull()?.protectionDomain?.codeSource
        val place = source?.location?.toString()
        return place?.let { found -> "$found@$home".takeIf { found.startsWith(RUNTIME) } ?: found }
    }

    fun absolute(path: String, folder: String): String? {
        val isAbsolute = path.startsWith('/') || path.startsWith("\\\\") || drive.matches(path)
        val whole = path.takeIf { isAbsolute } ?: "$folder/$path".takeIf { folder.isNotEmpty() }
        return whole?.let(::plain)
    }

    private fun plain(path: String): String {
        val steps = path.replace(oldChar = '\\', newChar = '/').split('/')
        val taken = steps.fold(emptyList<String>()) { before, step ->
            val isKept = step.isNotEmpty() || before.isEmpty()
            val climbed = before.dropLast(1).takeIf { step == ".." }
            climbed ?: before.takeIf { step == "." || !isKept } ?: (before + step)
        }
        return taken.joinToString("/")
    }
}
