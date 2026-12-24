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

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal

/**
 * An option of a [ViewMenu].
 *
 * @property label what it says.
 * @property isEnabled whether it can be chosen.
 * @property isSelected whether it is the one that was chosen before.
 * @property isTitle whether it is the title of a group and not an option.
 * @since 1.0.0
 */
@DavilsInternal
public class ViewOption(
    public val label: String,
    public val isEnabled: Boolean = true,
    public val isSelected: Boolean = false,
    public val isTitle: Boolean = false,
) {
    override fun equals(other: Any?): Boolean = other is ViewOption && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String =
        "ViewOption(label=$label, isEnabled=$isEnabled, isSelected=$isSelected, isTitle=$isTitle)"

    private fun values(): List<Any?> = listOf(label, isEnabled, isSelected, isTitle)
}
