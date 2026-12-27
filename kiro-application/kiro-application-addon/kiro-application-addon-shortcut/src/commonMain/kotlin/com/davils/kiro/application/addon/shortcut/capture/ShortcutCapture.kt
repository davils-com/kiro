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

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import com.davils.kiro.application.addon.shortcut.Limits
import com.davils.kiro.application.addon.shortcut.dispatch.internal.HeldKeys
import com.davils.kiro.application.addon.shortcut.key.KeySequence
import com.davils.kiro.application.addon.shortcut.key.Shortcut
import com.davils.kiro.application.addon.shortcut.key.internal.repetitionOf
import com.davils.kiro.application.addon.shortcut.keymap.KeymapImpl
import kotlin.time.TimeSource

/**
 * Records the keys a person presses for a binding, for the settings page of an application, which decides itself how
 * that looks. Create it with [rememberShortcutCapture] and place [shortcutCapture] on the element that records while
 * it has the focus.
 *
 * While it records and the element has the focus, no shortcut of the application starts an action, in no window. The
 * recording ends as soon as the element loses the focus, disappears or its window goes to the background, and every
 * shortcut works again. The Tab key and Escape are never recorded, so that a person can always leave the element; keys
 * the keyboard types a character with through AltGr are not either. A key that is held counts once.
 *
 * Use it on the thread of the user interface.
 *
 * @since 1.0.0
 */
@Stable
public class ShortcutCapture internal constructor(private val keymap: KeymapImpl?) {
    private val held: HeldKeys = HeldKeys(TimeSource.Monotonic)
    private var focused: Any? = null

    /**
     * Whether it records.
     *
     * @since 1.0.0
     */
    public var isRecording: Boolean by mutableStateOf(false)
        private set

    /**
     * What was recorded, or null before the first key.
     *
     * @since 1.0.0
     */
    public var recorded: KeySequence? by mutableStateOf(null)
        private set

    /**
     * Begins to record and forgets what was recorded before. The element may take the focus before this call or after
     * it.
     *
     * @since 1.0.0
     */
    public fun start() {
        recorded = null
        isRecording = true
        if (focused != null) keymap?.pause(this)
    }

    /**
     * Ends the recording and keeps [recorded].
     *
     * @since 1.0.0
     */
    public fun stop() {
        isRecording = false
        keymap?.resume(this)
    }

    override fun toString(): String = "ShortcutCapture(isRecording=$isRecording)"

    internal fun enter(element: Any) {
        focused = element
        if (isRecording) keymap?.pause(this)
    }

    internal fun leave(element: Any) {
        if (focused !== element) return
        focused = null
        held.clear()
        stop()
    }

    internal fun isRepeated(event: KeyEvent): Boolean {
        if (event.type == KeyEventType.KeyUp) held.release(event.key)
        val isHeld = event.type == KeyEventType.KeyDown && held.press(event.key)
        return repetitionOf(event) ?: isHeld
    }

    internal fun record(shortcut: Shortcut) {
        val before = recorded?.shortcuts.orEmpty()
        val kept = before.takeIf { shortcuts -> shortcuts.size < Limits.MAX_STROKES }.orEmpty()
        recorded = KeySequence(kept + shortcut)
    }
}
