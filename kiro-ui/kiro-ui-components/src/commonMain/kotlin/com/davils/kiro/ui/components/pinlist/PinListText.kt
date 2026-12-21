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

package com.davils.kiro.ui.components.pinlist

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal class PinListText(private val formats: Formats) {
    private val texts = ComponentTexts.pinList

    fun pin(name: String): String = texts.pin(name = name).text(formats)

    fun unpin(name: String): String = texts.unpin(name = name).text(formats)

    fun pinned(name: String): String = texts.nowPinned(name = name).text(formats)

    fun unpinned(name: String): String = texts.nowUnpinned(name = name).text(formats)

    override fun equals(other: Any?): Boolean = other is PinListText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
