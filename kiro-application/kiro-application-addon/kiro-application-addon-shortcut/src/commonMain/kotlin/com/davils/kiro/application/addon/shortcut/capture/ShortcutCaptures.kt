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

package com.davils.kiro.application.addon.shortcut.capture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.application.addon.shortcut.capture.internal.CaptureElement
import com.davils.kiro.application.addon.shortcut.dispatch.LocalKeymap
import com.davils.kiro.application.addon.shortcut.key.KeyModifier
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.internal.KeyNames
import com.davils.kiro.application.addon.shortcut.key.internal.Stroke
import com.davils.kiro.application.addon.shortcut.key.internal.isModifier
import com.davils.kiro.application.addon.shortcut.key.internal.strokeOf
import com.davils.kiro.application.addon.shortcut.keymap.impl

/**
 * Remembers a [ShortcutCapture] of the window, which stops when this call leaves the composition.
 *
 * @return the capture.
 * @since 1.0.0
 */
@Composable
public fun rememberShortcutCapture(): ShortcutCapture {
    val keymap = LocalKeymap.current
    val capture = remember(keymap) { ShortcutCapture(keymap?.impl) }
    DisposableEffect(capture) {
        onDispose { capture.stop() }
    }
    return capture
}

/**
 * Hands the keys that go to this element to [capture] while it records. Escape ends the recording, and so does leaving
 * the element, with the Tab key, with the mouse or in any other way.
 *
 * @param capture the capture.
 * @param platform the platform, which decides the key that is recorded as the primary modifier.
 * @return the modifier.
 * @since 1.0.0
 */
public fun Modifier.shortcutCapture(
    capture: ShortcutCapture,
    platform: KeyPlatform = KeyPlatform.current(),
): Modifier = this then CaptureElement(capture = capture, platform = platform)

internal fun ShortcutCapture.take(event: KeyEvent, platform: KeyPlatform): Boolean {
    val isRepeated = isRepeated(event)
    val stroke = strokeOf(event)
    val isLeft = !isRecording || stroke?.isTraversal == true
    if (isLeft) return false
    val isPress = event.type == KeyEventType.KeyDown && !isModifier(event.key) && !isRepeated
    if (isPress) stroke?.let { pressed -> take(stroke = pressed, platform = platform) }
    return true
}

private fun ShortcutCapture.take(stroke: Stroke, platform: KeyPlatform) {
    val isEnd = stroke.key == KeyNames.ESCAPE && stroke.modifiers.isEmpty()
    if (isEnd) return stop()
    record(shortcutOf(stroke = stroke, platform = platform))
}

private fun shortcutOf(stroke: Stroke, platform: KeyPlatform): Shortcut {
    val primary = KeyModifier.Meta.takeIf { platform.isApple } ?: KeyModifier.Control
    val held = stroke.modifiers.map { modifier -> KeyModifier.Primary.takeIf { modifier == primary } ?: modifier }
    return Shortcut(key = stroke.key, modifiers = held.toSet())
}
