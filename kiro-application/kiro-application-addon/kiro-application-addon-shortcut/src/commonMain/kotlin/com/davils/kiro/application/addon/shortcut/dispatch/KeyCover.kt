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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

/**
 * Tells the [KeyClaims] of the window, while it is in the composition, that a dialog lies over the window, so that the
 * menu bar of macOS rests like the rest of the window. A [ShortcutLayer] and the dialogs, sheets and questions of the
 * navigation have it; place it beside a dialog of your own that has neither. Outside of a [ShortcutHost] it does
 * nothing.
 *
 * @since 1.0.0
 */
@Composable
public fun KeyCover() {
    val claims = LocalKeyClaims.current
    val owner = remember { Any() }
    DisposableEffect(claims, owner) {
        claims?.cover(owner)
        onDispose { claims?.uncover(owner) }
    }
}
