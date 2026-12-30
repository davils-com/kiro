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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import com.davils.kiro.application.addon.shortcut.dispatch.internal.KeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LevelBox
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel
import com.davils.kiro.application.addon.shortcut.keymap.Keymap
import com.davils.kiro.application.addon.shortcut.keymap.impl
import com.davils.kiro.ui.core.focus.LocalInputModality
import com.davils.kiro.ui.core.focus.rememberFocusScopeState

/**
 * The [Keymap] of the [ShortcutHost] around the content, or null outside of one.
 *
 * @since 1.0.0
 */
public val LocalKeymap: ProvidableCompositionLocal<Keymap?> = staticCompositionLocalOf { null }

/**
 * Carries out the shortcuts of [keymap] in a window, around everything the window shows. The navigation places one in
 * every window itself; an application without it places one below its theme.
 *
 * A key goes to the element with the focus first and then outwards: to the innermost [ShortcutScope] around it, to the
 * scopes around that one, and last to the actions of the whole application. So a text field keeps the keys it edits
 * with, and only an action described with `isPreemptive` goes before it. A key that types a character never starts an
 * action while a text field has the focus.
 *
 * A web page in the window is the exception: on Windows, and in its frame in a browser, it keeps every key while it has
 * the keyboard, also those of an action described with `isPreemptive`.
 *
 * The host is a focus scope and takes the focus when it appears, so that the keys work before anything is focused.
 *
 * @param keymap the keymap.
 * @param modifier the modifier of the box around [content].
 * @param state the state that takes keys from elements beside the host, see [shortcutKeys].
 * @param content the content of the window.
 * @since 1.0.0
 */
@Composable
public fun ShortcutHost(
    keymap: Keymap,
    modifier: Modifier = Modifier,
    state: ShortcutHostState = rememberShortcutHostState(),
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val claims = remember { KeyClaims() }
    val dispatcher = remember(keymap) { KeyDispatcher(keymap = keymap.impl, claims = claims, scope = scope) }
    val layer = LocalFocusManager.current
    val focus = rememberFocusScopeState()
    val level = remember(dispatcher, layer, focus) {
        ShortcutLevel(context = null, parent = null, layer = layer, focus = focus)
    }
    DisposableEffect(state, dispatcher, level) {
        state.connect(dispatcher = dispatcher, level = level)
        onDispose { state.disconnect() }
    }
    val modality = LocalInputModality.current
    SideEffect { dispatcher.modality = modality }
    val window = LocalWindowInfo.current
    LaunchedEffect(dispatcher, window) {
        snapshotFlow { window.isWindowFocused }.collect { isFocused -> if (!isFocused) dispatcher.leave() }
    }
    CompositionLocalProvider(
        LocalKeymap provides keymap,
        LocalKeyDispatcher provides dispatcher,
        LocalKeyClaims provides claims,
    ) {
        LevelBox(
            dispatcher = dispatcher,
            level = level,
            isFocusTaken = true,
            modifier = modifier,
            content = content,
        )
    }
}
