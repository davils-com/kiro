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

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusAddress
import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.processVariable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.awt.EventQueue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val INBOX: Int = 64

private val retry: Duration = 10.seconds

private val longestPause: Duration = 1.minutes

internal class StatusNotifierTray(
    private val environment: (String) -> String? = ::processVariable,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val timeout: Duration = 3.seconds,
    private val grace: Duration = 3.seconds,
    private val pause: Duration = 1.seconds,
    private val post: (() -> Unit) -> Unit = { action -> EventQueue.invokeLater(action) },
) {
    private val content: MutableStateFlow<TrayContent?> = MutableStateFlow(null)
    private val shown: MutableStateFlow<Boolean> = MutableStateFlow(false)

    fun update(next: TrayContent) {
        content.value = next
    }

    suspend fun run(onSupport: (Boolean) -> Unit) {
        coroutineScope {
            val _ = launch {
                shown.collectLatest { isShown ->
                    if (!isShown) delay(grace)
                    onSupport(isShown)
                }
            }
            val _ = launch(dispatcher) { connected(pause) }
        }
    }

    override fun toString(): String = "StatusNotifierTray(isShown=${shown.value})"

    private tailrec suspend fun connected(wait: Duration) {
        val first = content.filterNotNull().first()
        val path = DbusAddress.of(environment)
        val connection = path?.let { found -> DbusConnection.open(found, dispatcher, timeout) }
        val isServed = connection != null && served(connection, first)
        val next = pause.takeIf { isServed } ?: wait
        delay(next)
        connected(minOf(a = next * 2, b = longestPause))
    }

    private suspend fun served(connection: DbusConnection, first: TrayContent): Boolean {
        var hasShown = false
        val watcher = WatcherLink(connection = connection, retry = retry) { isShown ->
            hasShown = hasShown || isShown
            shown.value = isShown
        }
        val item = TrayItem(connection = connection, first = first, post = post)
        val inbox = Channel<suspend () -> Unit>(INBOX)
        try {
            coroutineScope {
                connection.listen(
                    scope = this,
                    onCall = { call -> inbox.trySend { item.answer(call) }.isSuccess },
                    onClosed = { val _ = inbox.close() },
                    onSignal = watcher::heard,
                )
                val name = watcher.greet()
                if (name == null) connection.close()
                val following = launch { name?.let { own -> attempted { watcher.follow(own) } } }
                val changing = launch {
                    val changes = content.filterNotNull().takeUnless { name == null }
                    val _ = attempted { changes?.collect { next -> inbox.send { item.update(next) } } }
                }
                for (work in inbox) work()
                following.cancel()
                changing.cancel()
            }
        } finally {
            shown.value = false
            connection.close()
        }
        return hasShown
    }
}
