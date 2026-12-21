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

package com.davils.kiro.ui.components.hint

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal class HintText(private val formats: Formats) {
    fun of(text: String, keys: List<String>): String {
        if (keys.isEmpty()) return text
        val message = ComponentTexts.hint.description(text = text, shortcut = keys.joinToString(separator = " "))
        return message.text(formats)
    }

    override fun equals(other: Any?): Boolean = other is HintText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
