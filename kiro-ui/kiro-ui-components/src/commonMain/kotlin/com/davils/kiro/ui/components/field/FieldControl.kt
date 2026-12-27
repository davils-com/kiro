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

package com.davils.kiro.ui.components.field

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.primitive.slot.Held
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.translation.text

private const val SEPARATOR: String = ", "

/**
 * Binds a control to the [Field] around it, so that a screen reader says the label, the description, whether the field
 * is required and what is wrong with it together with the control, and a click on the label reaches the control.
 *
 * Every control of Kiro does this by itself; use it for a control of your own. Place it before the modifier that makes
 * the control focusable. Outside of a [Field] only [fallback] is used. A content description on the modifier of the
 * caller wins over the one this modifier sets.
 *
 * @param value what is chosen, for a control whose text would otherwise be hidden by its name, such as a select.
 * @param fallback the name of the control when no label names it, such as its placeholder.
 * @param isInvalid whether the value of the control is wrong, next to what the field says.
 * @param onActivate called when the label is clicked, after the control took the focus, such as to toggle a checkbox.
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.fieldControl(
    value: String? = null,
    fallback: String? = null,
    isInvalid: Boolean = false,
    onActivate: () -> Unit = {},
): Modifier {
    val field = LocalField.current
    val bond = field.bond
    val activate by rememberUpdatedState(onActivate)
    val focus = remember { FocusRequester() }
    val control = remember(focus) {
        {
            val _ = focus.requestFocus()
            activate()
        }
    }
    Held(slot = bond?.controls, value = control)
    val isWrong = isInvalid || field.isInvalid
    val problem = problemOf(isWrong = isWrong, errors = bond?.errors.orEmpty())
    val name = bond?.name ?: fallback
    val requirement = ComponentTexts.field.required.text()
    val texts = listOf(
        name,
        value,
        requirement.takeIf { field.isRequired },
        problem,
        bond?.run { descriptions.current },
    )
    val joined = texts.filterNotNull().joinToString(separator = SEPARATOR)
    val spoken = joined.takeIf { name != null }
    val described = Modifier.semantics {
        spoken?.let { text -> contentDescription = text }
        problem?.let(::error)
    }
    return this.then(described).focusRequester(focus)
}

@Composable
private fun problemOf(isWrong: Boolean, errors: List<String>): String? {
    if (!isWrong) return null
    return errors.joinToString(separator = SEPARATOR).ifEmpty { ComponentTexts.field.invalid.text() }
}
