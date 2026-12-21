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

package com.davils.kiro.ui.ai.modelselector

import androidx.compose.runtime.Immutable

/**
 * A model that a [ModelSelector] offers, as the caller names it; Kiro knows nothing about models or their providers.
 *
 * @property id what tells the model apart from the others; the selector reports the chosen model by it.
 * @property label the name of the model.
 * @property group the group the model is listed under, such as the team that runs it.
 * @property description a second line below the name, or `null` for none.
 * @property keywords more words that find the model in the search, such as an older name.
 * @since 1.0.0
 */
@Immutable
public class ModelOption(
    public val id: String,
    public val label: String,
    public val group: String,
    public val description: String? = null,
    public val keywords: List<String> = emptyList(),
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
        description: String? = this.description,
        keywords: List<String> = this.keywords,
    ): ModelOption = ModelOption(id = id, label = label, group = group, description = description, keywords = keywords)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ModelOption) return false
        return id == other.id &&
            label == other.label &&
            group == other.group &&
            description == other.description &&
            keywords == other.keywords
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = HASH * result + label.hashCode()
        result = HASH * result + group.hashCode()
        result = HASH * result + description.hashCode()
        result = HASH * result + keywords.hashCode()
        return result
    }

    override fun toString(): String =
        "ModelOption(id=$id, label=$label, group=$group, description=${description ?: "null"}, keywords=$keywords)"
}

private const val HASH: Int = 31
