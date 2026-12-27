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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.platform.foreign.windows.MessageWindow
import com.davils.kiro.platform.foreign.windows.WindowsSystem
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.isolated
import java.util.concurrent.CopyOnWriteArrayList

private const val DRAIN: String = "kiro.system.drain"

internal class ShutdownBlocks(private val system: WindowsSystem) {
    private val holds: MutableList<ShutdownBlock> = CopyOnWriteArrayList()
    private var shown: String? = null
    private var block: AutoCloseable? = null

    @Volatile
    var window: MessageWindow? = null

    @Volatile
    private var isDraining: Boolean = false

    val isHeld: Boolean get() = holds.isNotEmpty()

    @Suppress("MissingUseCall")
    fun hold(reason: String): AutoCloseable? {
        val hold = ShutdownBlock(reason, ::released)
        holds += hold
        val isShown = settled()
        if (!isShown) holds -= hold
        return hold.takeIf { isShown }
    }

    fun drain(isDraining: Boolean) {
        this.isDraining = isDraining
        val _ = settled()
    }

    override fun toString(): String = "ShutdownBlocks(${holds.size})"

    private fun released(hold: ShutdownBlock) {
        holds -= hold
        val _ = settled()
    }

    private fun settled(): Boolean {
        val found = window ?: return false
        return isolated { found.onThread { settle(found) } }.getOrNull() == true
    }

    @Synchronized
    private fun settle(window: MessageWindow): Boolean {
        val reason = holds.firstOrNull()?.reason ?: DRAIN.takeIf { isDraining }
        val next = reason.takeIf { found -> found != shown }?.let { found -> system.blockShutdown(window, found) }
        if (reason == null) block?.close()
        if (reason == null || next != null) {
            block = next
            shown = reason
        }
        return shown == reason
    }
}
