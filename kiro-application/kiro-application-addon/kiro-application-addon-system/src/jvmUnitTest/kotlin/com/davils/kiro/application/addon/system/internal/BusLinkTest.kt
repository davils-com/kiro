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

import io.kotest.core.spec.style.FunSpec
import io.kotest.core.test.testCoroutineScheduler
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds

private const val REFUSALS: Int = 9

private val ATTEMPTS: List<Long> = listOf(0, 1, 3, 7, 15, 31, 63, 123, 183, 243)

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalStdlibApi::class)
class BusLinkTest : FunSpec({
    coroutineTestScope = true

    test("waits longer after every refusal, up to a minute, until the bus is there") {
        val scheduler = testCoroutineScheduler
        val began = scheduler.currentTime
        val attempts = mutableListOf<Long>()
        val back = CompletableDeferred<FakeLink>()
        val link = BusLink(firstWait = 1.seconds, onLost = {}, onBack = { found -> val _ = back.complete(found) }) {
            attempts += (scheduler.currentTime - began) / 1.seconds.inWholeMilliseconds
            FakeLink().takeIf { attempts.size > REFUSALS }
        }
        withContext(StandardTestDispatcher(scheduler)) {
            link.open(this)
            "$link" shouldBe "BusLink(isConnected=false)"
            val found = back.await()
            "$link" shouldBe "BusLink(isConnected=true)"
            link.close()
            found.isClosed shouldBe true
        }
        attempts shouldBe ATTEMPTS
    }
})
