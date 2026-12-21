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

package com.davils.kiro.ui.ai.voiceselector

import androidx.compose.runtime.Immutable

/**
 * A voice that a [VoiceSelector] offers, as the caller names it; Kiro plays and synthesises nothing itself.
 *
 * @property id what tells the voice apart from the others; the selector reports the chosen voice by it.
 * @property label the name of the voice.
 * @property group the group the voice is listed under, such as its language.
 * @property attributes short facts shown as badges beside the name, such as its accent or its age; they also find
 * the voice in the search.
 * @property description a second line below the name, or `null` for none.
 * @since 1.0.0
 */
@Immutable
public class VoiceOption(
    public val id: String,
    public val label: String,
    public val group: String,
    public val attributes: List<String> = emptyList(),
    public val description: String? = null,
) {
    /**
     * Returns a copy of this option with the given values changed.
     *
     * @since 1.0.0
     */
    public fun copy(
        id: String = this.id,
        label: String = this.label,
        group: String = this.group,
        attributes: List<String> = this.attributes,
        description: String? = this.description,
    ): VoiceOption =
        VoiceOption(id = id, label = label, group = group, attributes = attributes, description = description)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VoiceOption) return false
        return id == other.id &&
            label == other.label &&
            group == other.group &&
            attributes == other.attributes &&
            description == other.description
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = HASH * result + label.hashCode()
        result = HASH * result + group.hashCode()
        result = HASH * result + attributes.hashCode()
        result = HASH * result + description.hashCode()
        return result
    }

    override fun toString(): String =
        "VoiceOption(id=$id, label=$label, group=$group, attributes=$attributes, description=${description ?: "null"})"
}

private const val HASH: Int = 31
