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
import com.davils.kiro.application.addon.secret.fixture.VAULT_PATH
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.rotate
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

private const val KEY: String = "vault-key"

private const val REVISION: String = "vault-revision"

private const val NEW: String = "the third one"

class TwoProcessesTest : FunSpec({
    context("a process that did not look for a while") {
        test("refuses a file older than the keychain remembers, and never lowers what it remembers") {
            scoped { scope ->
                val studio = Studio()
                val slow = studio.started(scope)
                val quick = studio.started(scope)
                slow.vault.put("one")
                quick.vault.put("the second")
                val between = studio.file(scope)
                quick.vault.put(NEW)
                val latest = studio.file(scope)
                val known = studio.keychain.valueOf(REVISION)
                studio.write(scope, VAULT_PATH, between)

                slow.vault.text().failureOrNull() shouldBe SecretFailure.Rollback
                slow.vault.delete(SecretName("other")).failureOrNull() shouldBe SecretFailure.Rollback
                studio.keychain.valueOf(REVISION) shouldBe known

                studio.write(scope, VAULT_PATH, latest)
                slow.vault.text().getOrNull() shouldBe NEW
                val _ = slow.stop()
                val _ = quick.stop()
            }
        }
    }

    context("a process that opens the vault while another one replaces the keys") {
        test("does not take the key for lost") {
            scoped { scope ->
                val studio = Studio()
                val rotating = studio.started(scope)
                rotating.vault.put("a")
                val rotated = MutableStateFlow(false)
                studio.keychain.onAccess = { name ->
                    if (name == KEY && !rotated.value) {
                        rotated.value = true
                        rotating.vault.rotate()
                    }
                }
                val opening = studio.started(scope)
                rotated.value shouldBe true
                opening.vault.state.value shouldBe VaultState.Open
                opening.host.health().status shouldBe HealthStatus.Up
                opening.vault.text().getOrNull() shouldBe "a"
                val _ = opening.stop()
                val _ = rotating.stop()
            }
        }

        test("does not put an old key over the new one") {
            scoped { scope ->
                val studio = Studio()
                val rotating = studio.started(scope)
                rotating.vault.put("a")
                studio.keychain.refused = KEY
                rotating.vault.rotate()
                studio.keychain.refused = null
                val seen = MutableStateFlow(0)
                val again = MutableStateFlow<Job?>(null)
                studio.keychain.onAccess = { name ->
                    if (name == KEY) seen.value += 1
                    if (name == KEY && seen.value == 2 && again.value == null) {
                        val rotation = scope.launch {
                            rotating.vault.rotate()
                        }
                        again.value = rotation
                        val _ = withTimeoutOrNull(1.seconds) { rotation.join() }
                    }
                }
                val opening = studio.started(scope)
                again.value?.join()
                studio.keychain.onAccess = {}
                val _ = opening.stop()
                val _ = rotating.stop()
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
            }
        }
    }
})
