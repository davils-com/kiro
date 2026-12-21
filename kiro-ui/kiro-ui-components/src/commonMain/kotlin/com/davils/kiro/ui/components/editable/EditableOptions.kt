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

package com.davils.kiro.ui.components.editable

import androidx.compose.runtime.Immutable

/**
 * How an [Editable] starts and ends an edit.
 *
 * @property activation which click on the text starts editing; Enter and F2 on the focused text always do.
 * @property isSubmittedOnBlur whether what was typed is kept when the input loses the focus; `false` drops it.
 * @property hasControls whether the buttons that start, keep and drop an edit are shown beside the text.
 * @since 1.0.0
 */
@Immutable
public class EditableOptions(
    public val activation: EditableActivation = EditableActivation.Click,
    public val isSubmittedOnBlur: Boolean = true,
    public val hasControls: Boolean = false,
) {
    /**
     * Returns a copy of this [EditableOptions] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        activation: EditableActivation = this.activation,
        isSubmittedOnBlur: Boolean = this.isSubmittedOnBlur,
        hasControls: Boolean = this.hasControls,
    ): EditableOptions = EditableOptions(
        activation = activation,
        isSubmittedOnBlur = isSubmittedOnBlur,
        hasControls = hasControls,
    )

    override fun equals(other: Any?): Boolean = other is EditableOptions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "EditableOptions(" +
        "activation=$activation, " +
        "isSubmittedOnBlur=$isSubmittedOnBlur, " +
        "hasControls=$hasControls)"

    private fun values(): List<Any?> = listOf(
        activation,
        isSubmittedOnBlur,
        hasControls,
    )
}
