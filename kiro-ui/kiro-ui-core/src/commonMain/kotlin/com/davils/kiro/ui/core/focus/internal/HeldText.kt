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

package com.davils.kiro.ui.core.focus.internal

import androidx.compose.ui.semantics.AccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextRange
import com.davils.kiro.ui.core.focus.TextEdit

internal class HeldText private constructor(
    private val length: Int,
    private val selection: TextRange,
    private val select: ((Int, Int, Boolean) -> Boolean)?,
    private val actions: Map<TextEdit, () -> Boolean>,
    val isEditable: Boolean,
) {
    val possible: Set<TextEdit>
        get() {
            val all = TextEdit.SelectAll.takeIf { length > 0 && select != null }
            return actions.keys + setOfNotNull(all)
        }

    fun perform(edit: TextEdit): Boolean {
        val action = actions[edit] ?: return edit == TextEdit.SelectAll && select(TextRange(start = 0, end = length))
        return select(selection) && action()
    }

    private fun select(range: TextRange): Boolean = select?.invoke(range.start, range.end, false) == true

    override fun toString(): String = "HeldText(possible=$possible)"

    companion object {
        val None: HeldText =
            HeldText(length = 0, selection = TextRange.Zero, select = null, actions = emptyMap(), isEditable = false)

        fun of(field: SemanticsConfiguration): HeldText {
            val actions = listOf(
                TextEdit.Cut to field.actionOf(SemanticsActions.CutText),
                TextEdit.Copy to field.actionOf(SemanticsActions.CopyText),
                TextEdit.Paste to field.actionOf(SemanticsActions.PasteText),
            )
            return HeldText(
                length = field.getOrNull(SemanticsProperties.EditableText)?.length ?: 0,
                selection = field.getOrNull(SemanticsProperties.TextSelectionRange) ?: TextRange.Zero,
                select = field.actionOf(SemanticsActions.SetSelection),
                actions = actions.mapNotNull { [edit, action] -> action?.let { found -> edit to found } }.toMap(),
                isEditable = field.getOrNull(SemanticsProperties.IsEditable) == true,
            )
        }

        private fun <T : Function<Boolean>> SemanticsConfiguration.actionOf(
            key: SemanticsPropertyKey<AccessibilityAction<T>>,
        ): T? = getOrNull(key)?.action
    }
}
