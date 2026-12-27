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

package com.davils.kiro.platform.audio.session.internal.linux

import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.Volatile
import kotlin.time.Duration

internal class MprisSession(
    private val scope: CoroutineScope,
    private val name: String,
    private val pauses: List<Duration>,
    private val connect: suspend () -> DbusConnection?,
    private val serve: (DbusConnection) -> MprisService,
) {
    private val ended = CompletableDeferred<Unit>()
    private var keeping: Job? = null

    @Volatile
    private var connection: DbusConnection? = null

    suspend fun start(): Boolean {
        val loss = opened() ?: return false
        keeping = scope.launch { keep(loss) }
        return true
    }

    private suspend fun opened(): Job? {
        val found = connect() ?: return null
        val loss = CompletableDeferred<Unit>()
        val isServed = serve(found).start(scope = scope, name = name) {
            val _ = loss.complete(Unit)
        }
        if (!isServed) found.close()
        connection = found.takeIf { isServed }
        return loss.takeIf { isServed }
    }

    private suspend fun keep(first: Job) {
        var loss: Job? = first
        while (loss != null) {
            loss.join()
            loss = pauses.firstNotNullOfOrNull { pause ->
                delay(pause)
                opened()
            }
        }
        val _ = ended.complete(Unit)
    }

    suspend fun awaitEnd() {
        ended.await()
    }

    suspend fun emit(interfaceName: String, member: String, signature: String, write: DbusWriter.() -> Unit) {
        val _ = connection?.emit(
            path = Mpris.PATH,
            interfaceName = interfaceName,
            member = member,
            signature = signature,
            write = write,
        )
    }

    fun close() {
        keeping?.cancel()
        connection?.close()
    }
}
