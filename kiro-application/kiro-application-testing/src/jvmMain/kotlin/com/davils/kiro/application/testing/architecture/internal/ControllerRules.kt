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

package com.davils.kiro.application.testing.architecture.internal

import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.testing.architecture.ArchitectureViolation
import kotlinx.coroutines.CoroutineScope
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText

private const val SCOPE: String = "takes a CoroutineScope. A controller launches with its own launch"

private const val INIT: String = "has an init block. The work of a controller begins in onStart"

private val INVISIBLE: Regex = Regex(
    """${"\"\"\""}[\s\S]*?${"\"\"\""}|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\])'|//[^\n]*|/\*[\s\S]*?\*/""",
)

private val INITIALIZER: Regex = Regex("""\binit\s*\{""")

internal class ControllerRules(private val sources: List<Path>) : ArchitectureRule {
    override fun check(found: CompiledClass): List<ArchitectureViolation> {
        val isController = found.isOwn && !found.isOutside && found.isA(Controller::class.java)
        if (!isController) return emptyList()
        val problems = listOfNotNull(
            SCOPE.takeIf { takesScope(found) },
            INIT.takeIf { INITIALIZER.containsMatchIn(sourceOf(found).replace(regex = INVISIBLE, replacement = "")) },
        )
        return problems.map(found::violation)
    }

    private fun takesScope(found: CompiledClass): Boolean = found.type.declaredConstructors.any { constructor ->
        constructor.parameterTypes.any { type -> CoroutineScope::class.java.isAssignableFrom(type) }
    }

    private fun sourceOf(found: CompiledClass): String {
        val directory = found.type.packageName.replace(oldChar = '.', newChar = '/')
        val file = "$directory/${found.source.orEmpty()}"
        val source = sources.map { root -> root.resolve(file) }.firstOrNull(Path::exists)
        return checkNotNull(source) { "The source of $found is not in $sources" }.readText()
    }
}
