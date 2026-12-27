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

package com.davils.kiro.platform.web.drive.internal.linux

import com.davils.kiro.platform.web.drive.internal.remote.RemoteCommand
import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.view.ViewGesture
import com.davils.kiro.platform.web.view.ViewInput
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kiro.platform.web.view.ViewPoint
import com.davils.kore.core.annotation.DavilsInternal
import java.awt.event.KeyEvent
import java.util.concurrent.ConcurrentHashMap

internal class GtkInput(private val send: (RemoteMessage) -> Unit) : ViewInput {
    private val handlers: Map<Int, (KeyEvent) -> Unit> = mapOf(
        KeyEvent.KEY_PRESSED to ::onPressed,
        KeyEvent.KEY_TYPED to ::onTyped,
        KeyEvent.KEY_RELEASED to ::onReleased,
    )
    private val held = ConcurrentHashMap<Int, Int>()

    @Volatile
    private var last: Int = KeyEvent.VK_UNDEFINED

    @Volatile
    private var isSaid: Boolean = false

    @Volatile
    private var half: Char? = null

    override fun point(gesture: ViewGesture, at: ViewPoint, button: Int) {
        val message = place(message = RemoteMessage(RemoteCommand.Point).byte(gesture.ordinal), at = at)
        send(message.number(button).number(maskOf(at)))
    }

    override fun scroll(at: ViewPoint, across: Double, down: Double) {
        val message = place(message = RemoteMessage(RemoteCommand.Scroll), at = at)
        message.decimal(bounded(across)).decimal(bounded(down))
        send(message.number(maskOf(at)))
    }

    override fun type(event: KeyEvent): Boolean {
        val handler = handlers[event.id] ?: return false
        handler(event)
        return true
    }

    override fun compose(text: String, cursor: Int) {
        val message = RemoteMessage(RemoteCommand.Compose).text(text)
        send(message.number(cursor.coerceAtLeast(0)))
    }

    override fun write(text: String) {
        send(RemoteMessage(RemoteCommand.Write).text(text))
    }

    override fun focus(isFocused: Boolean) {
        held.clear()
        isSaid = false
        send(RemoteMessage(RemoteCommand.Focus).flag(isFocused))
    }

    private fun onPressed(event: KeyEvent) {
        last = event.keyCode
        val symbol = KeySymbols.of(event)
        isSaid = symbol != null && KeySymbols.isLetter(symbol)
        symbol?.let { key -> press(symbol = key, event = event) }
    }

    private fun onTyped(event: KeyEvent) {
        val letter = event.keyChar
        val isNew = !isSaid
        val first = half
        isSaid = false
        half = letter.takeIf(Char::isHighSurrogate)
        val isPlain = letter != KeyEvent.CHAR_UNDEFINED && !letter.isISOControl() && !letter.isSurrogate()
        if (letter.isLowSurrogate() && first != null) write("$first$letter")
        if (isPlain && isNew) press(symbol = KeySymbols.of(letter), event = event)
    }

    private fun onReleased(event: KeyEvent) {
        isSaid = false
        val symbol = held.remove(event.keyCode)
        symbol?.let { key -> key(isDown = false, symbol = key, event = event) }
    }

    private fun press(symbol: Int, event: KeyEvent) {
        held[last] = symbol
        key(isDown = true, symbol = symbol, event = event)
    }

    private fun key(isDown: Boolean, symbol: Int, event: KeyEvent) {
        val message = RemoteMessage(RemoteCommand.Type).flag(isDown)
        send(message.number(symbol).number(KeySymbols.modifiersOf(event)))
    }

    private fun place(message: RemoteMessage, at: ViewPoint): RemoteMessage =
        message.decimal(bounded(at.left)).decimal(bounded(at.top))

    private fun bounded(value: Double): Double =
        value.takeIf(Double::isFinite)?.coerceIn(minimumValue = -FARTHEST, maximumValue = FARTHEST) ?: 0.0

    private fun maskOf(at: ViewPoint): Int = at.modifiers.sumOf { modifier -> masks.getValue(modifier) }

    private companion object {
        const val FARTHEST: Double = 1_000_000.0
        val masks: Map<ViewModifier, Int> = mapOf(
            ViewModifier.Shift to KeySymbols.SHIFT,
            ViewModifier.Control to KeySymbols.CONTROL,
            ViewModifier.Alt to KeySymbols.ALT,
            ViewModifier.Meta to KeySymbols.META,
        )
    }
}
