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

package com.davils.kiro.application.addon.slf4j

import com.davils.kheck.core.sink.custom.sink
import com.davils.kheck.slf4j.Slf4jBridge
import com.davils.kheck.testing.CapturingSink
import com.davils.kiro.application.addon.logging.Logging
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.version.SemanticVersion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.slf4j.LoggerFactory

private const val EARLY: String = "logged before the start"

private const val LATE: String = "logged while it runs"

private fun bridged(scope: CoroutineScope, sink: CapturingSink): Application = kiro(scope) {
    identity {
        name = "studio"
        version = SemanticVersion(major = 1, minor = 0, patch = 0)
    }
    kaddon {
        install(Logging) { kheck { sink("memory", sink) } }
        install(Slf4j)
    }
}

private suspend fun withScope(block: suspend (CoroutineScope) -> Unit) {
    val scope = CoroutineScope(SupervisorJob())
    try {
        block(scope)
    } finally {
        scope.cancel()
    }
}

class Slf4jTest : FunSpec({
    context("the SLF4J addon") {
        test("writes what is logged through SLF4J, also before its start, into the logging") {
            withScope { scope ->
                val sink = CapturingSink()
                val logger = LoggerFactory.getLogger("org.example.library")
                logger.info(EARLY)
                val application = bridged(scope = scope, sink = sink)
                application.start().failureOrNull() shouldBe null
                Slf4jBridge.isAttached shouldBe true
                logger.info(LATE)
                application.stop().isClean shouldBe true
                sink.messages shouldContain EARLY
                sink.messages shouldContain LATE
                Slf4jBridge.isAttached shouldBe false
            }
        }

        test("leaves the bridge to the application that started last") {
            withScope { scope ->
                val first = CapturingSink()
                val second = CapturingSink()
                val older = bridged(scope = scope, sink = first)
                val newer = bridged(scope = scope, sink = second)
                older.start().failureOrNull() shouldBe null
                newer.start().failureOrNull() shouldBe null
                older.stop().isClean shouldBe true
                Slf4jBridge.isAttached shouldBe true
                LoggerFactory.getLogger("org.example.other").warn(LATE)
                newer.stop().isClean shouldBe true
                first.messages shouldNotContain LATE
                second.messages shouldContain LATE
            }
        }
    }
})
