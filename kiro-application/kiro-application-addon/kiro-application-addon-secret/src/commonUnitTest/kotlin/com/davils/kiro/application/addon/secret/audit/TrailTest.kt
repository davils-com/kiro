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
import com.davils.kiro.application.addon.secret.SecretVault
import com.davils.kiro.application.addon.secret.audit.internal.AuditChain
import com.davils.kiro.application.addon.secret.fixture.AUDIT_PATH
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.primitive.Crypto
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.io.bytestring.encodeToByteString

private const val WRITE: String = "secret.write"

private const val SEAL: String = "audit.seal"

private const val TORN: String = "The audit trail does not hold the last seal the vault remembers"

private const val FILLED: Int = 2_100

private val chain: AuditChain = AuditChain(Crypto())

private fun linesOf(text: String): List<String> {
    val content = text.trimEnd()
    return content.lines()
}

private suspend fun linked(bodies: List<String>, first: String = AuditChain.GENESIS): List<String> {
    var previous = first
    return bodies.map { body ->
        val line = chain.linked(body, previous)
        previous = chain.hashOf(line)
        line
    }
}

private suspend fun Studio.keep(scope: CoroutineScope, path: String, lines: List<String>) {
    val text = lines.joinToString(separator = "\n", postfix = "\n")
    write(scope, path, text.encodeToByteString())
}

private suspend fun Studio.fill(scope: CoroutineScope) {
    val lines = linesOf(textOf(scope, AUDIT_PATH))
    val body = "2026-01-01T00:00:00Z secret.read ${"x".repeat(n = 4_000)} Succeeded"
    keep(scope, AUDIT_PATH, lines + linked(List(FILLED) { body }, chain.hashOf(lines.last())))
}

private suspend fun SecretVault.report(): AuditReport {
    val checked = maintenance.verifyAudit()
    return checked.getOrNull().shouldNotBeNull()
}

class TrailTest : FunSpec({
    context("the trail of a vault") {
        test("misses an entry that was taken out, also when every line after it was linked anew") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                val lines = linesOf(studio.textOf(scope, AUDIT_PATH))
                val left = lines.filterNot { line -> WRITE in line || SEAL in line }
                studio.keep(scope, AUDIT_PATH, linked(left.map { line -> line.substringBeforeLast(' ') }))

                val application = studio.started(scope)
                val vault = application.vault
                vault.report().isIntact shouldBe false
                vault.put("b")
                vault.lock()
                vault.report().isIntact shouldBe false
                application.host.health().status shouldBe HealthStatus.Degraded
                vault.lock()
                val _ = application.stop()
                studio.logging.messages.filter { message -> message == TORN } shouldHaveSize 1
            }
        }

        test("is checked in all its files") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.fill(scope)
                studio.opened(scope) { vault -> vault.text().getOrNull() shouldBe "a" }
                studio.opened(scope) { vault ->
                    val report = vault.report()
                    report.isIntact shouldBe true
                    (report.entries > FILLED) shouldBe true
                }
                val archive = studio.names(scope, "logs://secrets").single { name -> name.startsWith("audit-") }
                val path = "logs://secrets/$archive"
                val sound = linesOf(studio.textOf(scope, path))
                val changed = listOf(
                    sound.map { line -> line.replace(oldValue = WRITE, newValue = "secret.list") },
                    sound.dropLast(1),
                )
                changed.forEach { lines ->
                    studio.keep(scope, path, lines)
                    studio.opened(scope) { vault -> vault.report().isIntact shouldBe false }
                }
                studio.delete(scope, path)
                studio.opened(scope) { vault -> vault.report().isIntact shouldBe false }
            }
        }

        test("begins with the vault, not with what stands before it") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault ->
                    vault.put("a")
                    vault.maintenance.reset().failureOrNull() shouldBe null
                    vault.put("b")
                }
                studio.opened(scope) { vault -> vault.report().isIntact shouldBe true }
            }
        }
    }
})
