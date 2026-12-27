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

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import com.davils.kiro.application.addon.shortcut.action.ShortcutContext
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LevelBox
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalShortcutLevel
import com.davils.kiro.application.addon.shortcut.dispatch.internal.ShortcutLevel
import com.davils.kiro.ui.core.focus.rememberFocusScopeState

/**
 * The part of a window in which the actions of [context] apply: while the focus of the keyboard is inside. Scopes may
 * lie in each other, and the innermost one goes first. The content handles the actions with [ShortcutHandler].
 *
 * A scope also works in a dialog, where the actions of the whole application rest. Outside of a [ShortcutHost] it
 * shows its content and nothing else. It is a focus scope, which keeps the focus when its focused element disappears.
 *
 * @param context the context.
 * @param modifier the modifier of the box around [content].
 * @param isFocusTaken whether the scope takes the focus when it appears, so that its actions apply at once, such as for
 *   the main part of a page.
 * @param content the content.
 * @since 1.0.0
 */
@Composable
public fun ShortcutScope(
    context: ShortcutContext,
    modifier: Modifier = Modifier,
    isFocusTaken: Boolean = false,
    content: @Composable () -> Unit,
) {
    Level(context = context, modifier = modifier, isFocusTaken = isFocusTaken, content = content)
}

/**
 * Lets the actions that are described with `isAvailableInDialogs` work inside a dialog or a sheet, which otherwise
 * takes every key for itself. Place it directly in the dialog; those the navigation opens have one.
 *
 * @param modifier the modifier of the box around [content].
 * @param content the content of the dialog.
 * @since 1.0.0
 */
@Composable
public fun ShortcutLayer(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    KeyCover()
    Level(context = null, modifier = modifier, isFocusTaken = false, content = content)
}

@Composable
private fun Level(
    context: ShortcutContext?,
    modifier: Modifier,
    isFocusTaken: Boolean,
    content: @Composable () -> Unit,
) {
    val dispatcher = LocalKeyDispatcher.current
    val parent = LocalShortcutLevel.current
    val focus = rememberFocusScopeState()
    val layer = LocalFocusManager.current
    if (dispatcher == null || parent == null) {
        Box(modifier = modifier, propagateMinConstraints = true) { content() }
        return
    }
    val level = remember(context, parent, layer, focus) {
        ShortcutLevel(context = context, parent = parent, layer = layer, focus = focus)
    }
    LaunchedEffect(dispatcher, level) {
        snapshotFlow { level.focus.hasFocus }.collect { hasFocus ->
            val isLeft = !hasFocus && dispatcher.pending?.level === level
            if (isLeft) dispatcher.cancel()
        }
    }
    LevelBox(
        dispatcher = dispatcher,
        level = level,
        isFocusTaken = isFocusTaken,
        modifier = modifier,
        content = content,
    )
}
