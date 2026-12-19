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

package com.davils.kiro.application.addon.shortcut.overview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.application.addon.shortcut.dispatch.internal.LocalKeyDispatcher
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.shortcutText
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.kbd.KbdGroup
import com.davils.kiro.ui.components.kbd.KbdStyle
import com.davils.kiro.ui.components.kbd.kbdStyle
import com.davils.kiro.ui.components.text.Text

/**
 * Shows the keys of a sequence that has begun and waits for its next shortcut, such as `Ctrl+K …` in a status bar,
 * and nothing else. A screen reader tells it as well.
 *
 * @param modifier the modifier of the keys.
 * @param style the style of the keys.
 * @param waiting the text after the keys that says that more is expected.
 * @since 1.0.0
 */
@Composable
public fun PendingShortcut(modifier: Modifier = Modifier, style: KbdStyle = kbdStyle(), waiting: String = "\u2026") {
    val dispatcher = LocalKeyDispatcher.current ?: return
    val pending = dispatcher.pending ?: return
    val shortcuts = pending.strokes.map { stroke -> Shortcut(key = stroke.key, modifiers = stroke.modifiers) }
    val text = shortcutText(KeySequence(shortcuts), dispatcher.keymap.platform)
    val polite = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    KbdGroup(modifier = modifier.then(polite), style = style) {
        Kbd(style = style) { Text(text) }
        Text(waiting)
    }
}
