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

package com.davils.kiro.ui.components.skipnav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import com.davils.kiro.ui.core.focus.FocusScopeState

/**
 * Ties a [SkipNavLink] to the content it skips to, which is marked with [skipNavTarget]. Create it with
 * [rememberSkipNavState].
 *
 * Use it on the thread of the user interface.
 *
 * @since 1.0.0
 */
@Stable
public class SkipNavState {
    internal val scope: FocusScopeState = FocusScopeState()

    /**
     * Whether the marked content or an element in it holds the focus.
     *
     * @since 1.0.0
     */
    public val hasFocus: Boolean get() = scope.hasFocus

    /**
     * Moves the focus to the beginning of the marked content: to the element with `initialFocus()` in it, else to the
     * content itself, from where the Tab key leads to its first element.
     *
     * @return whether the content is shown and took the focus.
     * @since 1.0.0
     */
    public fun skip(): Boolean {
        scope.forget()
        return scope.requestFocus()
    }

    override fun toString(): String = "SkipNavState(hasFocus=$hasFocus)"
}

/**
 * Remembers the [SkipNavState] of a page.
 *
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberSkipNavState(): SkipNavState = remember { SkipNavState() }
