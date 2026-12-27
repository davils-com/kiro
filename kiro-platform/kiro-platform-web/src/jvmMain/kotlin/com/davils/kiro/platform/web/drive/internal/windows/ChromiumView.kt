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

package com.davils.kiro.platform.web.drive.internal.windows

import com.davils.kiro.platform.web.drive.internal.remote.RemoteCommand
import com.davils.kiro.platform.web.drive.internal.remote.RemoteEvent
import com.davils.kiro.platform.web.drive.internal.remote.RemoteMessage
import com.davils.kiro.platform.web.drive.internal.remote.RemoteReader
import com.davils.kiro.platform.web.drive.internal.remote.RemoteView
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.ViewBounds
import com.davils.kiro.platform.web.view.ViewCommand
import com.davils.kiro.platform.web.view.ViewKey
import com.davils.kiro.platform.web.view.ViewKeys
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

internal class ChromiumView(private val send: (RemoteMessage) -> Unit) :
    NativeView,
    ViewKeys,
    RemoteView {
    private val keyboard = MutableStateFlow(false)
    private val leaving = MutableSharedFlow<Boolean>(
        extraBufferCapacity = EXITS,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    private val pressed = MutableSharedFlow<ViewKey>(
        extraBufferCapacity = PRESSES,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    @Volatile
    private var kept: Set<ViewKey> = emptySet()

    override val handlers: Map<RemoteEvent, (RemoteReader) -> Unit> = mapOf(
        RemoteEvent.Focused to { reader -> keyboard.value = reader.flag() },
        RemoteEvent.Left to { reader -> val _ = leaving.tryEmit(reader.flag()) },
        RemoteEvent.Pressed to ::onPressed,
    )

    override val focus: StateFlow<Boolean> = keyboard.asStateFlow()

    override val exits: SharedFlow<Boolean> = leaving.asSharedFlow()

    override val presses: SharedFlow<ViewKey> = pressed.asSharedFlow()

    override fun keep(keys: Set<ViewKey>) {
        require(keys.size <= KEYS) { "At most $KEYS keys can be kept" }
        kept = keys.toSet()
        val message = RemoteMessage(RemoteCommand.Keep).number(keys.size)
        keys.forEach { key ->
            val _ = message.number(WindowsKeys.codeOf(key)).number(WindowsKeys.maskOf(key))
        }
        send(message)
    }

    override fun attach(window: Long, isBelow: Boolean) {
        send(RemoteMessage(RemoteCommand.Attach).wide(window))
    }

    override fun place(bounds: ViewBounds, clip: ViewBounds) {
        val message = RemoteMessage(RemoteCommand.Place)
        listOf(bounds, clip).forEach { area ->
            listOf(area.left, area.top, area.width, area.height).forEach { length ->
                val _ = message.decimal(length.takeIf(Double::isFinite) ?: 0.0)
            }
        }
        send(message)
    }

    override fun reach(isOpen: Boolean): Unit = Unit

    override fun replay(at: Long): Unit = Unit

    override fun edit(command: ViewCommand): Unit = Unit

    override fun focus(isFocused: Boolean) {
        send(RemoteMessage(RemoteCommand.Focus).flag(isFocused))
    }

    override fun detach() {
        send(RemoteMessage(RemoteCommand.Attach).wide(0L))
    }

    override fun clear() {
        keyboard.value = false
    }

    private fun onPressed(reader: RemoteReader) {
        val code = reader.number()
        val mask = reader.number()
        val key = kept.firstOrNull { key -> WindowsKeys.codeOf(key) == code && WindowsKeys.maskOf(key) == mask }
        val _ = key?.let(pressed::tryEmit)
    }

    private companion object {
        const val EXITS: Int = 8
        const val PRESSES: Int = 64
        const val KEYS: Int = 256
    }
}
