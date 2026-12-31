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

package com.davils.kiro.ui.core.focus

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import com.davils.kiro.ui.core.focus.internal.TextInputElement

/**
 * The [InputModality] of the composition, or null outside of a [com.davils.kiro.ui.core.ThemeProvider], where every
 * focus counts as visible.
 *
 * @since 1.0.0
 */
public val LocalInputModality: ProvidableCompositionLocal<InputModality?> = staticCompositionLocalOf { null }

/**
 * Returns whether the control of this interaction source holds the focus and the user works with the keyboard, which
 * is when the control shows its focus ring.
 *
 * @return a state that is true while the focus is visible.
 * @since 1.0.0
 */
@Composable
public fun InteractionSource.collectIsFocusVisibleAsState(): State<Boolean> {
    val isFocused by collectIsFocusedAsState()
    val modality = LocalInputModality.current
    return remember(this, modality) {
        derivedStateOf { isFocused && modality?.isKeyboard != false }
    }
}

/**
 * Marks an element that takes text, so that [InputModality.isTextInput] knows the keys that type into it. Every text
 * field of Kiro has it; a text field of Compose Foundation needs it, in front of the field.
 *
 * It also lets a [focusScope] around the field cut, copy and paste in it from a menu, see [FocusScopeState.edit]. What
 * the field refuses, such as copying a password, is refused there too.
 *
 * In a browser it also holds the last line of a text while that line is empty. Chrome and Safari name the end of the
 * line before as the place of the cursor there, so that Compose writes on the wrong line.
 *
 * @param state the state of the field, which knows what can be undone, or `null` when a menu offers no undo for it.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.textInput(state: TextFieldState? = null): Modifier = this.then(TextInputElement(state))

/**
 * Lets [LocalInputModality] know about the keys and the pointer in a layer of its own, such as a popup, whose events do
 * not reach the [com.davils.kiro.ui.core.ThemeProvider]. Without it a control in the popup shows no focus ring to
 * someone who opened it with the mouse and goes on with the keyboard. Use it on the outermost element of the layer.
 *
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.layerInput(): Modifier {
    val modality = LocalInputModality.current ?: return this
    return trackInputModality(modality)
}

internal fun Modifier.trackInputModality(modality: InputModality): Modifier {
    val keyed = onPreviewKeyEvent { event ->
        if (event.type == KeyEventType.KeyDown) modality.onKeyboard()
        false
    }
    return keyed.pointerInput(modality) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type == PointerEventType.Press) modality.onPointer()
            }
        }
    }
}
