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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import com.davils.kiro.ui.core.focus.internal.FocusScopeElement

/**
 * Remembers a [FocusScopeState] that survives as long as the saved state of its place in the composition.
 *
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberFocusScopeState(): FocusScopeState =
    rememberSaveable(saver = FocusScopeState.SAVER) { FocusScopeState() }

/**
 * Keeps the focus of the keyboard in order around its content, such as a window, a page or a dialog:
 *
 * - **Enter.** With [isEntered] the scope takes the focus when it appears, as [FocusScopeState.requestFocus] does,
 *   unless an element in it already has the focus. Where neither an element that had it nor one with an initial focus
 *   belongs to the scope itself, a scope inside it that has one takes it, such as the page inside a tab.
 * - **Keep.** When the element with the focus disappears or is disabled, such as a button that is disabled while it
 *   saves, the innermost scope around it takes the focus, so that the keyboard never goes dead. Nothing happens while
 *   another element, another window or an embedded component has the focus.
 * - **Return.** The state remembers the last element with the focus among those with a [focusAnchor], which every
 *   component of Kiro has.
 *
 * A scope is no stop of the Tab key: it can hold the focus only until the next element takes it. It does not draw a
 * focus ring.
 *
 * @param state the state of the scope.
 * @param isEnabled whether the content may take the focus; `false` for content that is on its way out.
 * @param isEntered whether the scope takes the focus when it appears.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.focusScope(
    state: FocusScopeState,
    isEnabled: Boolean = true,
    isEntered: Boolean = false,
): Modifier = this
    .focusProperties { onEnter = { if (!isEnabled) cancelFocusChange() } }
    .then(FocusScopeElement(state = state, isEnabled = isEnabled, isEntered = isEntered))
