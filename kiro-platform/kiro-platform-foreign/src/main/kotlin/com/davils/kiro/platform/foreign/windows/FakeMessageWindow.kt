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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment

/**
 * A [MessageWindow] for tests that runs every action at once and hands messages to its handler when a test sends them.
 *
 * @property name the name it was opened with.
 * @property scope the scope it was opened with.
 * @param handler answers its messages.
 * @constructor Opens the window.
 * @since 1.0.0
 */
@DavilsInternal
public class FakeMessageWindow(
    public val name: String,
    public val scope: WindowScope,
    private val handler: MessageHandler,
) : MessageWindow {
    @Volatile
    private var isClosed: Boolean = false

    override val handle: MemorySegment = MemorySegment.NULL

    override val isOpen: Boolean get() = !isClosed

    /**
     * Sends a message the way the window procedure would, contained.
     *
     * @param message the number of the message.
     * @param wParam the first parameter.
     * @param lParam the second parameter.
     * @return the answer of the handler, or `null` if it left the message, threw or the window is closed.
     * @since 1.0.0
     */
    public fun send(message: Int, wParam: Long = 0, lParam: Long = 0): Long? {
        if (isClosed) return null
        return isolated { handler.handle(message, wParam, lParam) }.getOrNull()
    }

    override fun <T> onThread(action: () -> T): T {
        check(!isClosed) { "The window is closed" }
        return action()
    }

    override fun close() {
        isClosed = true
    }

    /**
     * Shows the scope and whether it is open.
     *
     * @return the window as text.
     * @since 1.0.0
     */
    override fun toString(): String = "FakeMessageWindow(scope=$scope, isOpen=$isOpen)"
}
