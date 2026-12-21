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

package com.davils.kiro.ui.components.tagsinput

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.components.texts.ComponentTexts

internal class TagTexts(private val formats: Formats) {
    fun remove(tag: String): String = ComponentTexts.tagsInput.remove(tag = tag).text(formats)

    fun added(tag: String): String = ComponentTexts.tagsInput.added(tag = tag).text(formats)

    fun removed(tag: String): String = ComponentTexts.tagsInput.removed(tag = tag).text(formats)

    fun refused(tag: String): String = ComponentTexts.tagsInput.refused(tag = tag).text(formats)

    override fun equals(other: Any?): Boolean = other is TagTexts && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
