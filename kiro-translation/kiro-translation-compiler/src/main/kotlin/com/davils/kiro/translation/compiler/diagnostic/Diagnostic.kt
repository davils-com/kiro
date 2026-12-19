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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.translation.compiler.diagnostic

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.text.SafeText

internal class Diagnostic(
    val code: DiagnosticCode,
    val place: Place?,
    val detail: String,
    val severity: Severity = Severity.Error,
) {
    val message: String get() = "${code.description}: ${SafeText.text(detail)}"

    fun render(): String {
        val start = place?.let { found -> "${found.file}:${found.line}:${found.column}: " }.orEmpty()
        return "$start${severity.name.lowercase()}: [${code.id}] $message"
    }
}
