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
package com.davils.kiro.application.addon.secret

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

private const val WRITES: Int = 20

class CancellationTest : FunSpec({
    context("a write that is cancelled as it gets the lock") {
        listOf("data", "logs").forEach { area ->
            test("gives the lock of $area back") {
                scoped { scope ->
                    val studio = Studio()
                    val application = studio.started(scope)
                    repeat(WRITES) { index ->
                        val writing = scope.launch(start = CoroutineStart.LAZY) { application.vault.put("v$index") }
                        studio.onLock(area) { writing.cancel() }
                        writing.join()
                        studio.onLock(area) {}
                    }
                    application.vault.put("last")
                    application.vault.text().getOrNull() shouldBe "last"
                    application.host.health().status shouldBe HealthStatus.Up
                    application.stop().isClean shouldBe true
                }
            }
        }
    }
})
