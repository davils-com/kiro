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

package com.davils.kiro.ui.components.sortablelist

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal class SortableListText(private val formats: Formats) {
    private val texts = ComponentTexts.sortableList

    fun handle(name: String): String = texts.handle(name = name).text(formats)

    fun grabbed(name: String, position: Int, count: Int): String =
        texts.grabbed(name = name, position = position.toLong(), count = count.toLong()).text(formats)

    fun moved(name: String, position: Int, count: Int): String =
        texts.moved(name = name, position = position.toLong(), count = count.toLong()).text(formats)

    fun dropped(name: String, position: Int, count: Int): String =
        texts.dropped(name = name, position = position.toLong(), count = count.toLong()).text(formats)

    fun cancelled(name: String, position: Int, count: Int): String =
        texts.cancelled(name = name, position = position.toLong(), count = count.toLong()).text(formats)

    override fun equals(other: Any?): Boolean = other is SortableListText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
