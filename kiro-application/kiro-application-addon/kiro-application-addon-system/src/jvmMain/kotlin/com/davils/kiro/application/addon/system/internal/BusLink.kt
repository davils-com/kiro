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

package com.davils.kiro.application.addon.system.internal

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.Volatile
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val longestWait: Duration = 60.seconds

internal class BusLink<T : Link>(
    private val firstWait: Duration,
    private val onLost: () -> Unit,
    private val onBack: (T) -> Unit,
    private val connect: suspend () -> T?,
) {
    @Volatile
    var link: T? = null
        private set

    @Volatile
    private var isClosed: Boolean = false

    suspend fun open(scope: CoroutineScope) {
        val opened = connect()
        link = opened
        val _ = scope.launch {
            val first = opened ?: reconnected(firstWait)
            if (opened == null) back(first)
            follow(first)
        }
    }

    fun close() {
        isClosed = true
        link?.close()
    }

    override fun toString(): String = "BusLink(isConnected=${link != null})"

    private tailrec suspend fun follow(connected: T) {
        connected.awaitEnd()
        if (isClosed) return
        link = null
        connected.close()
        onLost()
        val next = reconnected(firstWait)
        back(next)
        follow(next)
    }

    private fun back(next: T) {
        link = next
        if (isClosed) return next.close()
        onBack(next)
    }

    private tailrec suspend fun reconnected(wait: Duration): T {
        delay(wait)
        return connect() ?: reconnected(minOf(a = wait * 2, b = longestWait))
    }
}
