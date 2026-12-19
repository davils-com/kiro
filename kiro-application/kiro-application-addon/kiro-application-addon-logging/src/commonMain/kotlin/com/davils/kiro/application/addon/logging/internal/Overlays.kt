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

package com.davils.kiro.application.addon.logging.internal

import com.davils.kaddon.core.extension.Extension
import com.davils.kaddon.core.extension.Extensions
import com.davils.kiro.application.addon.logging.LoggingOverlay

internal class Overlays(
    private val extensions: Extensions<LoggingOverlay>,
    private val provider: KheckLoggingProvider,
) {
    fun attach() {
        extensions.values.value.forEach(::attach)
    }

    suspend fun follow() {
        var isLaid = extensions.values.value.isNotEmpty()
        extensions.values.collect { found ->
            if (isLaid && found.isEmpty()) {
                val _ = provider.overlay {}
            }
            found.forEach(::attach)
            isLaid = found.isNotEmpty()
        }
    }

    private fun attach(extension: Extension<LoggingOverlay>) {
        extension.value.attach { block -> provider.overlay(block) }
    }
}
