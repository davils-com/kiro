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
import androidx.compose.runtime.currentCompositeKeyHashCode
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.ui.core.focus.internal.FocusAnchorElement
import com.davils.kiro.ui.core.focus.internal.InitialFocusElement
import com.davils.kiro.ui.core.focus.internal.OwnKeyElement

/**
 * Lets every [focusScope] around this element return the focus to it. Place it before the modifier that makes the
 * element focusable, such as `clickable`.
 *
 * @param key names the element within its scopes, stable over time; by default its place in the composition. An
 *   element in a list that can change names itself, such as with the id of its row.
 * @return the modifier.
 * @since 1.0.0
 */
@Composable
public fun Modifier.focusAnchor(key: String? = null): Modifier {
    val place = currentCompositeKeyHashCode.toString()
    return this.then(FocusAnchorElement(key ?: place))
}

/**
 * Makes this element the one that takes the focus when the [focusScope] around it is entered and no element is
 * remembered. Outside of a scope the element takes the focus when it appears. Place it before the modifier that makes
 * the element focusable.
 *
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.initialFocus(): Modifier = this.then(InitialFocusElement)

/**
 * Calls [onKey] for a key only while this element itself has the focus, not while an element in it has it. A field or
 * a button in a card keeps its keys that way. Place it before the modifier that makes the element focusable; the key
 * arrives before that modifier sees it.
 *
 * @param onKey handles the key and returns whether it is used up.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.onOwnKeyEvent(onKey: (event: KeyEvent) -> Boolean): Modifier = this.then(OwnKeyElement(onKey))
