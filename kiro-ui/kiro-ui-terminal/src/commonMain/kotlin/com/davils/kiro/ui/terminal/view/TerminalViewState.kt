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

package com.davils.kiro.ui.terminal.view

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.pointer.PointerIcon
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.TerminalScreen

/**
 * What a [TerminalView] shows. Another [screen] is drawn without composing anything again, so it can change with every
 * picture of the display.
 *
 * Use it from the thread of the user interface.
 *
 * @param screen what to show first.
 * @since 1.0.0
 */
@Stable
public class TerminalViewState(screen: TerminalScreen = TerminalScreen.Empty) {
    internal val requester: FocusRequester = FocusRequester()

    internal var draft: String by mutableStateOf("")

    /**
     * What the terminal shows.
     *
     * @since 1.0.0
     */
    public var screen: TerminalScreen by mutableStateOf(screen)

    /**
     * The marked cells of [screen], such as the selected ones. A later mark lies over an earlier one.
     *
     * @since 1.0.0
     */
    public var marks: List<ScreenMark> by mutableStateOf(emptyList())

    /**
     * How the pointer looks over the terminal.
     *
     * @since 1.0.0
     */
    public var pointer: PointerIcon by mutableStateOf(PointerIcon.Text)

    /**
     * What a screen reader says next, such as the end of a command. Every other text is said once.
     *
     * @since 1.0.0
     */
    public var announcement: String by mutableStateOf("")

    /**
     * How many cells fit, or `null` before the view was laid out.
     *
     * @since 1.0.0
     */
    public var grid: TerminalGrid? by mutableStateOf(null)
        internal set

    /**
     * Gives the keyboard to the terminal. It does nothing while the terminal does not show.
     *
     * @since 1.0.0
     */
    public fun focus() {
        if (grid != null) requester.requestFocus()
    }
}
