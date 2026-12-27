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

import com.davils.kiro.platform.foreign.windows.MessageHandler
import com.davils.kiro.platform.foreign.windows.WindowsMessages
import com.davils.kiro.platform.foreign.windows.WindowsSystem
import com.davils.kore.core.annotation.DavilsInternal
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration

private const val ALLOWED: Long = 1

private const val REFUSED: Long = 0

private const val HANDLED: Long = 0

private val Resumes: Set<Int> = setOf(WindowsMessages.POWER_RESUME_AUTOMATIC, WindowsMessages.POWER_RESUME_SUSPEND)

private val Sessions: Map<Int, (SystemSink) -> Unit> = mapOf(
    WindowsMessages.SESSION_LOCK to { sink -> sink.locked(true) },
    WindowsMessages.SESSION_UNLOCK to { sink -> sink.locked(false) },
    WindowsMessages.SESSION_CONSOLE_CONNECT to { sink -> sink.active(true) },
    WindowsMessages.SESSION_REMOTE_CONNECT to { sink -> sink.active(true) },
    WindowsMessages.SESSION_LOGON to { sink -> sink.active(true) },
    WindowsMessages.SESSION_CONSOLE_DISCONNECT to { sink -> sink.active(false) },
    WindowsMessages.SESSION_REMOTE_DISCONNECT to { sink -> sink.active(false) },
    WindowsMessages.SESSION_LOGOFF to { sink -> sink.active(false) },
)

internal class WindowsMessageHandler(
    private val sink: SystemSink,
    private val system: WindowsSystem,
    private val blocks: ShutdownBlocks,
    private val hold: Duration,
) : MessageHandler {
    private val drain: AtomicReference<CompletableFuture<Unit>?> = AtomicReference(null)
    private val handlers: Map<Int, (Long) -> Long> = mapOf(
        WindowsMessages.POWER_BROADCAST to ::power,
        WindowsMessages.WTS_SESSION_CHANGE to ::session,
        WindowsMessages.TIME_CHANGE to { _ -> time() },
        WindowsMessages.SETTING_CHANGE to { _ -> setting() },
        WindowsMessages.QUERY_END_SESSION to { _ -> query() },
        WindowsMessages.END_SESSION to ::ended,
    )

    override fun handle(message: Int, wParam: Long, lParam: Long): Long? = handlers[message]?.invoke(wParam)

    override fun toString(): String = "WindowsMessageHandler(isDraining=${drain.get() != null})"

    private fun power(event: Long): Long {
        val code = event.toInt()
        if (code == WindowsMessages.POWER_SUSPEND) sink.suspending(null) {}
        if (code in Resumes) sink.resumed()
        return ALLOWED
    }

    private fun session(event: Long): Long {
        Sessions[event.toInt()]?.invoke(sink)
        return HANDLED
    }

    private fun time(): Long {
        sink.clockChanged()
        system.timeZone()?.let(sink::zoneChanged)
        return HANDLED
    }

    private fun setting(): Long {
        system.timeZone()?.let(sink::zoneChanged)
        system.locale()?.let { found -> sink.localeChanged(readingOf(found)) }
        return HANDLED
    }

    private fun query(): Long {
        if (blocks.isHeld) return REFUSED
        blocks.drain(true)
        return ALLOWED
    }

    private fun ended(isEnding: Long): Long {
        if (isEnding != 0L) {
            blocks.drain(true)
            blocks.window?.serveUntil(draining(), hold)
        }
        blocks.drain(false)
        return HANDLED
    }

    private fun draining(): CompletableFuture<Unit> {
        val drained = CompletableFuture<Unit>()
        if (!drain.compareAndSet(null, drained)) return drain.get() ?: drained
        sink.shutdownPending { val _ = drained.complete(Unit) }
        return drained
    }
}
