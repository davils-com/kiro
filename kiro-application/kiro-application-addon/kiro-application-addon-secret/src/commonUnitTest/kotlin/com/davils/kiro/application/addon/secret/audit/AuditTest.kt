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
package com.davils.kiro.application.addon.secret.audit

import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.audit.internal.AuditChain
import com.davils.kiro.application.addon.secret.fixture.AUDIT_PATH
import com.davils.kiro.application.addon.secret.fixture.Database
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.audit.AuditEntry
import com.davils.krypt.core.audit.AuditOutcome
import com.davils.krypt.primitive.Crypto
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.bytestring.encodeToByteString

private const val FILLED: Int = 2_100

private val FILLER: String = "2026-01-01T00:00:00Z secret.read ${"x".repeat(n = 4_000)} Succeeded"

private val chain: AuditChain = AuditChain(Crypto())

private const val WRITE: String = "secret.write"

private const val VALUE: String = "never-in-a-log"

private fun actionsOf(text: String): List<String> = linesOf(text).map { line ->
    val action = line.substringAfter(' ')
    action.substringBeforeLast(' ')
}

private fun linesOf(text: String): List<String> {
    val content = text.trimEnd()
    return content.lines()
}

private suspend fun SecretVault.report(): AuditReport {
    val checked = maintenance.verifyAudit()
    return checked.getOrNull().shouldNotBeNull()
}

class AuditTest : FunSpec({
    context("the audit trail") {
        test("tells what was done to which secret and how it ended, never a value") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.NotFound
                    vault.put(VALUE)
                    vault.text().getOrNull() shouldBe VALUE
                    vault.delete(Database).getOrNull() shouldBe true
                }
                val text = studio.textOf(scope, AUDIT_PATH)
                text shouldNotContain VALUE
                val actions = actionsOf(text).filterNot { action -> action.startsWith("keyset") }
                actions shouldContainInOrder listOf(
                    "vault.open vault Succeeded",
                    "secret.read database/password Refused",
                    "$WRITE database/password Succeeded",
                    "secret.read database/password Succeeded",
                    "secret.delete database/password Succeeded",
                    "vault.lock vault Succeeded",
                )
                actions.last() shouldStartWith "audit.seal"
            }
        }

        test("is intact until someone changes, removes or adds a line") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.opened(scope) { vault ->
                    val report = vault.report()
                    report.isIntact shouldBe true
                    report.seals shouldBe 1
                }
                val sound = studio.textOf(scope, AUDIT_PATH)
                val lines = linesOf(sound)
                val changed = listOf(
                    lines.map { line -> line.replace(oldValue = WRITE, newValue = "secret.read") },
                    lines.filterNot { line -> WRITE in line },
                    lines.take(2) + lines[1] + lines.drop(2),
                    lines + "nothing",
                )
                changed.forEach { broken ->
                    val text = broken.joinToString(separator = "\n", postfix = "\n")
                    studio.write(scope, AUDIT_PATH, text.encodeToByteString())
                    val application = studio.started(scope) { isOpenedAtStart = false }
                    val report = application.vault.report()
                    report.isIntact shouldBe false
                    val _ = application.stop()
                }
            }
        }

        test("is refused when a seal was made with another key") {
            scoped { scope ->
                val studio = Studio()
                val other = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                other.opened(scope) { vault -> vault.put("a") }
                studio.write(scope, AUDIT_PATH, other.read(scope, AUDIT_PATH).shouldNotBeNull())
                studio.opened(scope) { vault -> vault.report().isIntact shouldBe false }
            }
        }

        test("goes to the sinks of the application as well") {
            scoped { scope ->
                val taken = mutableListOf<AuditEntry>()
                Studio().opened(scope, { audit { sink { entry -> taken += entry } } }) { vault -> vault.put("a") }
                val found = taken.map { entry -> entry.action.value to entry.outcome }
                found shouldContainInOrder listOf(
                    "vault.open" to AuditOutcome.Succeeded,
                    WRITE to AuditOutcome.Succeeded,
                    "vault.lock" to AuditOutcome.Succeeded,
                )
            }
        }

        test("that fails degrades the health, and refuses the access when it is required") {
            scoped { scope ->
                val failing = MutableStateFlow(false)
                val studio = Studio()
                val lenient = studio.started(scope) { audit { sink { _ -> check(!failing.value) } } }
                lenient.vault.put("a")
                failing.value = true
                lenient.vault.text().getOrNull() shouldBe "a"
                lenient.host.health().status shouldBe HealthStatus.Degraded
                failing.value = false
                lenient.vault.text().getOrNull() shouldBe "a"
                lenient.host.health().status shouldBe HealthStatus.Up
                val _ = lenient.stop()

                val strict = studio.started(scope) {
                    audit {
                        isRequired = true
                        sink { _ -> check(!failing.value) }
                    }
                }
                strict.vault.text().getOrNull() shouldBe "a"
                failing.value = true
                strict.vault.text().failureOrNull() shouldBe SecretFailure.AuditUnavailable
                strict.vault.delete(Database).failureOrNull() shouldBe SecretFailure.AuditUnavailable
                val maintenance = strict.vault.maintenance
                maintenance.rotate().failureOrNull() shouldBe SecretFailure.AuditUnavailable
                strict.vault.lock()
                strict.vault.unlock().failureOrNull() shouldBe SecretFailure.AuditUnavailable
                failing.value = false
                strict.vault.text().getOrNull() shouldBe "a"
                val _ = strict.stop()
            }
        }

        test("begins a new file when the old one is large, and goes on with its chain") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val lines = linesOf(studio.textOf(scope, AUDIT_PATH)).toMutableList()
                repeat(FILLED) {
                    val previous = chain.hashOf(lines.last())
                    lines += chain.linked(FILLER, previous)
                }
                val filled = lines.joinToString(separator = "\n", postfix = "\n")
                studio.write(scope, AUDIT_PATH, filled.encodeToByteString())
                studio.opened(scope) { vault ->
                    vault.text().getOrNull() shouldBe "a"
                    vault.report().isIntact shouldBe true
                }
                val text = studio.textOf(scope, AUDIT_PATH)
                actionsOf(text).first() shouldStartWith "audit.continue"
            }
        }
    }
})
