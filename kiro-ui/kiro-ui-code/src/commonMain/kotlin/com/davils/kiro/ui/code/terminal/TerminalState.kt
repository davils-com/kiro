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

package com.davils.kiro.ui.code.terminal

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.components.scrollarea.scrollToLast

/**
 * The scroll position of a [Terminal] and whether it follows new output.
 *
 * While the end of the output is shown, the terminal follows the lines that come; once the user scrolls away from the
 * end it stays where it is until the user returns to the end or calls [scrollToEnd].
 *
 * @since 1.0.0
 */
@Stable
public class TerminalState internal constructor(internal val list: LazyListState) {
    /**
     * Whether the terminal follows new output.
     *
     * @since 1.0.0
     */
    public var isFollowing: Boolean by mutableStateOf(true)
        internal set

    /**
     * Scrolls to the newest line and follows new output again.
     *
     * @since 1.0.0
     */
    public suspend fun scrollToEnd() {
        isFollowing = true
        list.scrollToLast()
    }

    internal fun settle() {
        isFollowing = !list.canScrollForward
    }

    override fun toString(): String = "TerminalState(isFollowing=$isFollowing)"
}

/**
 * Remembers the scroll position of a [Terminal].
 *
 * @return the remembered state, which follows new output at first.
 * @since 1.0.0
 */
@Composable
public fun rememberTerminalState(): TerminalState {
    val list = rememberLazyListState()
    return remember(list) { TerminalState(list = list) }
}
