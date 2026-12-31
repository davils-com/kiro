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

package com.davils.kiro.application.addon.shortcut.dispatch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalShortcutLevel
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel

/**
 * Reaches a [ShortcutHost] from an element that belongs to its window but lies beside it, such as the title bar.
 *
 * Create it with [rememberShortcutHostState], give it to the host and set [shortcutKeys] on the element. With
 * [ShortcutHostContent] the element also knows what the content of the host knows.
 *
 * @since 1.0.0
 */
@Stable
public class ShortcutHostState internal constructor() {
    internal var dispatcher: KeyDispatcher? by mutableStateOf(null)
        private set

    internal var level: ShortcutLevel? by mutableStateOf(null)
        private set

    internal fun connect(dispatcher: KeyDispatcher, level: ShortcutLevel) {
        this.dispatcher = dispatcher
        this.level = level
    }

    internal fun disconnect() {
        dispatcher = null
        level = null
    }

    internal fun preview(event: KeyEvent): Boolean =
        level?.let { found -> dispatcher?.preview(event = event, level = found) } == true

    internal fun handle(event: KeyEvent): Boolean =
        level?.let { found -> dispatcher?.handle(event = event, level = found) } == true

    override fun toString(): String = "ShortcutHostState(isConnected=${level != null})"
}

/**
 * Remembers the state of a [ShortcutHost].
 *
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberShortcutHostState(): ShortcutHostState = remember { ShortcutHostState() }

/**
 * Shows [content] beside the [ShortcutHost] of [state] as if it lay in the host: it reads the same [LocalKeymap] and
 * [LocalKeyClaims], its [ShortcutHandler]s work in the window, and [rememberShortcutRunner] starts the actions of the
 * window. Its keys reach the host through [shortcutKeys].
 *
 * @param state the state of the host.
 * @param content the content, such as a menu bar in the title bar.
 * @since 1.0.0
 */
@Composable
public fun ShortcutHostContent(state: ShortcutHostState, content: @Composable () -> Unit) {
    val dispatcher = state.dispatcher
    CompositionLocalProvider(
        LocalKeymap provides dispatcher?.keymap,
        LocalKeyDispatcher provides dispatcher,
        LocalKeyClaims provides dispatcher?.claims,
        LocalShortcutLevel provides state.level,
        content = content,
    )
}

/**
 * Hands the keys that go to this element or to what it holds to the [ShortcutHost] of [state], as if the element lay
 * in the host: the element with the focus gets a key first, and the actions of the window and of the whole application
 * follow. Without a host in the composition the keys do nothing.
 *
 * @param state the state of the host.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.shortcutKeys(state: ShortcutHostState): Modifier = this
    .onPreviewKeyEvent(state::preview)
    .onKeyEvent(state::handle)
