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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.job
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds

private const val ROUNDS: Int = 200

private suspend fun visited(
    leaks: MutableList<Throwable>,
    isListening: Boolean,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    val handler = CoroutineExceptionHandler { _, failure -> leaks += failure }
    val scope = CoroutineScope(SupervisorJob() + dispatcher + handler)
    DbusMock(greeting = "OK 1234".takeIf { isListening } ?: "REJECTED") { call -> reply(call) }.use { bus ->
        bus.start(scope)
        val path = checkNotNull(DbusAddress.of(bus.environment))
        val connection = DbusConnection.open(path = path, dispatcher = dispatcher, timeout = 5.seconds)
        connection?.listen(scope) {}
        connection?.close()
    }
    scope.coroutineContext.job.cancelAndJoin()
}

class DbusMockTest : FunSpec({
    context("a bus for tests") {
        test("leaves no failure behind when it is closed") {
            val leaks = CopyOnWriteArrayList<Throwable>()

            repeat(ROUNDS) { round -> visited(leaks = leaks, isListening = round % 2 == 0) }
            leaks.map(Throwable::stackTraceToString).shouldBeEmpty()
        }
    }
})
