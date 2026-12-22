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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.core.focus.internal.FocusMark
import com.davils.kiro.ui.core.focus.internal.FocusScopeNode

/**
 * Remembers which element of a [focusScope] held the focus last, so that the focus returns to it, also after the
 * content left the composition and came back, such as a page after a back. Create it with [rememberFocusScopeState].
 *
 * Only the position of an element is kept, never what it shows. Use it on the thread of the user interface.
 *
 * @since 1.0.0
 */
@Stable
public class FocusScopeState internal constructor(internal var mark: FocusMark?) {
    internal var node: FocusScopeNode? = null

    /**
     * Whether the scope or an element in it holds the focus.
     *
     * @since 1.0.0
     */
    public var hasFocus: Boolean by mutableStateOf(false)
        internal set

    /**
     * Creates the state of a scope that never held the focus.
     *
     * @since 1.0.0
     */
    public constructor() : this(mark = null)

    /**
     * Moves the focus into the scope: to the element that held it last, else to the element with [initialFocus], else
     * to the scope itself, from where the Tab key leads to its first element.
     *
     * @return whether the scope is shown and took the focus.
     * @since 1.0.0
     */
    public fun requestFocus(): Boolean = node?.enter() ?: false

    /**
     * Gives the focus away, such as when Escape leaves a scope in a layer of its own. Without a call the scope keeps
     * the focus when the element that held it goes away.
     *
     * @since 1.0.0
     */
    public fun release() {
        node?.release()
    }

    /**
     * Forgets the element that held the focus last, so that the next [requestFocus] starts at the beginning.
     *
     * @since 1.0.0
     */
    public fun forget() {
        mark = null
    }

    override fun toString(): String = "FocusScopeState(hasFocus=$hasFocus, isRemembered=${mark != null})"

    internal companion object {
        val SAVER: Saver<FocusScopeState, Any> = Saver(
            save = { state -> state.mark?.run { arrayListOf(key, index, count) } },
            restore = { saved -> FocusScopeState(mark = FocusMark.of(saved)) },
        )
    }
}
