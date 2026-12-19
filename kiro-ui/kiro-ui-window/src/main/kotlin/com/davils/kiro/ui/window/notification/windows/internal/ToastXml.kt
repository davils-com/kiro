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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsInternal

internal object ToastXml {
    private const val REPLACEMENT: String = "\uFFFD"

    private val entities: Map<Char, String> =
        mapOf('&' to "&amp;", '<' to "&lt;", '>' to "&gt;", '"' to "&quot;", '\'' to "&apos;")

    fun of(spec: NotificationSpec): String {
        val buttons = spec.buttons.mapIndexed { index, button ->
            element(name = "action", attributes = mapOf("content" to button.label, "arguments" to "$index"))
        }
        val lines = listOf(spec.title, spec.message).filter(String::isNotEmpty)
        val texts = lines.map { line -> element(name = "text", children = listOf(escaped(line))) }
        val binding = element(name = "binding", attributes = mapOf("template" to "ToastGeneric"), children = texts)
        val parts = listOfNotNull(
            element(name = "visual", children = listOf(binding)),
            element(name = "actions", children = buttons).takeIf { buttons.isNotEmpty() },
            element(name = "audio", attributes = mapOf("silent" to "true")).takeIf { spec.isSilent },
        )
        val duration = "long".takeIf { spec.urgency == NotificationUrgency.Critical } ?: "short"
        return element(name = "toast", attributes = mapOf("duration" to duration), children = parts)
    }

    private fun element(
        name: String,
        attributes: Map<String, String> = emptyMap(),
        children: List<String> = emptyList(),
    ): String {
        val written = attributes.map { [key, value] -> """ $key="${escaped(value)}"""" }
        return "<$name${written.joinToString(separator = "")}>${children.joinToString(separator = "")}</$name>"
    }

    private fun escaped(text: String): String {
        val characters = text.mapIndexed { index, character -> entities[character] ?: allowed(text, index) }
        return characters.joinToString(separator = "")
    }

    private fun allowed(text: String, index: Int): String {
        val character = text[index]
        val isHead = character.isHighSurrogate() && text.getOrNull(index + 1)?.isLowSurrogate() == true
        val isTail = character.isLowSurrogate() && text.getOrNull(index - 1)?.isHighSurrogate() == true
        val isLone = character.isSurrogate() && !isHead && !isTail
        val isForbidden = character < ' ' || character in '\uFFFE'..'\uFFFF' || isLone
        return REPLACEMENT.takeIf { isForbidden } ?: "$character"
    }
}
