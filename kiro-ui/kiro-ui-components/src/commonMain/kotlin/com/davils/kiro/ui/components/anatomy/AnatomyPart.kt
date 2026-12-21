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

package com.davils.kiro.ui.components.anatomy

import androidx.compose.runtime.Immutable

/**
 * A part of the content of an [Anatomy] and its label.
 *
 * @property key the key that the part was marked with by `Modifier.anatomyPart`.
 * @property label the text that names the part.
 * @since 1.0.0
 */
@Immutable
public class AnatomyPart(
    public val key: String,
    public val label: String,
) {
    /**
     * Returns a copy of this [AnatomyPart] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(key: String = this.key, label: String = this.label): AnatomyPart = AnatomyPart(
        key = key,
        label = label,
    )

    override fun equals(other: Any?): Boolean = other is AnatomyPart && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "AnatomyPart(" +
        "key=$key, " +
        "label=$label)"

    private fun values(): List<Any?> = listOf(
        key,
        label,
    )
}
