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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.shortcut.dispatch.internal

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.davils.kiro.ui.core.focus.LocalHostKeys
import com.davils.kiro.ui.core.focus.focusScope
import com.davils.kore.core.annotation.DavilsInternal

@Composable
internal fun LevelBox(
    dispatcher: KeyDispatcher,
    level: ShortcutLevel,
    isFocusTaken: Boolean,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    DisposableEffect(level) {
        level.open()
        onDispose { level.close() }
    }
    val keys = Modifier
        .onPreviewKeyEvent { event -> dispatcher.preview(event = event, level = level) }
        .onKeyEvent { event -> dispatcher.handle(event = event, level = level) }
        .focusScope(state = level.focus, isEntered = isFocusTaken)
    val preemptive = remember(dispatcher, level) { PreemptiveKeys(dispatcher = dispatcher, level = level) }
    Box(modifier = modifier.then(keys), propagateMinConstraints = true) {
        CompositionLocalProvider(
            LocalShortcutLevel provides level,
            LocalHostKeys provides preemptive,
            content = content,
        )
    }
}
