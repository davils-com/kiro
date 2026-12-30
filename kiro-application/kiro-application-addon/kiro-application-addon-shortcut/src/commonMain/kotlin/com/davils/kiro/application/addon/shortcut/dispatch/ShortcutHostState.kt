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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel

/**
 * Reaches a [ShortcutHost] from an element that belongs to its window but lies beside it, such as the title bar.
 *
 * Create it with [rememberShortcutHostState], give it to the host and set [shortcutKeys] on the element.
 *
 * @since 1.0.0
 */
@Stable
public class ShortcutHostState internal constructor() {
    private var dispatcher: KeyDispatcher? = null
    private var level: ShortcutLevel? = null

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
