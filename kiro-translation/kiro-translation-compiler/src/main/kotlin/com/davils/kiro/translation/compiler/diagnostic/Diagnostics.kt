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

package com.davils.kiro.translation.compiler.diagnostic

internal class Diagnostics {
    private val found: MutableList<Diagnostic> = mutableListOf()

    val hasErrors: Boolean get() = found.any { diagnostic -> diagnostic.severity == Severity.Error }

    val all: List<Diagnostic>
        get() = found.sortedWith(
            compareBy({ it.place?.file.orEmpty() }, { it.place?.line ?: 0 }, { it.place?.column ?: 0 }, { it.code }),
        )

    fun report(code: DiagnosticCode, place: Place?, detail: String, severity: Severity = Severity.Error) {
        found += Diagnostic(code = code, place = place, detail = detail, severity = severity)
    }
}
