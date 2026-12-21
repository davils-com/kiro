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

import com.davils.kiro.application.addon.secret.audit.AuditReport
import com.davils.kiro.application.addon.secret.fixture.BrokenService
import com.davils.kiro.application.addon.secret.fixture.MemoryKeychain
import com.davils.kiro.application.addon.secret.fixture.Studio
import com.davils.kiro.application.addon.secret.fixture.put
import com.davils.kiro.application.addon.secret.fixture.scoped
import com.davils.kiro.application.addon.secret.fixture.text
import com.davils.kiro.application.addon.secret.fixture.vault
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.validation.report.ValidationException
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.keyset.kms.KeyManagementService
import com.davils.krypt.keyset.kms.LocalKms
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.primitive.key.SecretKey
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

private val Name: SecretName = SecretName("a")

private fun serviceOf(seed: Byte, uri: String = "hsm://a"): KeyManagementService {
    val key = SecretKey.of(SecretBytes.adopt(ByteArray(size = 32) { seed }))
    return LocalKms(crypto = Crypto(), key = key, keyUri = uri)
}

class SecretsBuilderTest : FunSpec({
    context("the description of the vault") {
        test("is checked at once") {
            scoped { scope ->
                val refused = shouldThrow<ValidationException> {
                    Studio().application(scope) {
                        lockAfter = Duration.ZERO
                        minimumPassphrase = 4
                        service = "with space"
                        keyService(serviceOf(1))
                    }
                }
                val violations = refused.report.violations
                violations.map { violation -> violation.code }.toSet() shouldBe setOf(
                    ViolationCodes.INVALID_LOCK_AFTER,
                    ViolationCodes.INVALID_PASSPHRASE,
                    ViolationCodes.INVALID_SERVICE,
                    ViolationCodes.AMBIGUOUS_PROTECTION,
                )
            }
        }

        test("shows its settings and nothing else") {
            val builder = SecretsBuilder()
            builder.lockAfter = 1.minutes
            "${builder.build()}" shouldBe "SecretsConfiguration(lockAfter=1m, minimumProtection=Passphrase, " +
                "audit=AuditConfiguration(isRequired=false, sinks=0))"
        }
    }

    context("a key service of the application") {
        test("protects the vault instead of the keychain") {
            scoped { scope ->
                val studio = Studio()
                val describe: SecretsBuilder.() -> Unit = {
                    keychain = null
                    keyService(serviceOf(1))
                }
                studio.opened(scope, describe) { vault ->
                    vault.protection shouldBe Protection.KeyService
                    vault.put("a")
                    vault.maintenance.rotate().failureOrNull() shouldBe null
                }
                studio.keychain.kept.isEmpty() shouldBe true
                studio.opened(scope, describe) { vault -> vault.text().getOrNull() shouldBe "a" }
                val others = mapOf(
                    serviceOf(2) to SecretFailure.Damaged,
                    serviceOf(1, "hsm://b") to SecretFailure.Refused,
                    BrokenService() to SecretFailure.Unavailable,
                )
                others.forEach { [service, failure] ->
                    studio.opened(scope, {
                        keychain = null
                        keyService(service)
                    }) { vault -> vault.text().failureOrNull() shouldBe failure }
                }
                studio.opened(scope) { vault ->
                    vault.text().failureOrNull() shouldBe SecretFailure.Refused
                }
            }
        }

        test("does not open a vault of the keychain") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope) { vault -> vault.put("a") }
                studio.opened(scope, {
                    keychain = null
                    keyService(serviceOf(1))
                }) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Refused }
            }
        }

        test("that fails at the first start leaves no vault") {
            scoped { scope ->
                val studio = Studio()
                studio.opened(scope, {
                    keychain = null
                    keyService(BrokenService())
                }) { vault -> vault.text().failureOrNull() shouldBe SecretFailure.Unavailable }
                studio.opened(scope) { vault -> vault.put("a") }
            }
        }
    }

    context("the names and values") {
        test("of secrets follow the rule") {
            val good = listOf("a", "database/password", "A-1_b.c/d", "x".repeat(SecretName.MAX_LENGTH))
            good.map { text -> SecretName.parseOrNull(text)?.value } shouldBe good
            val bad = listOf("", "/a", "a/", "a//b", "a b", "../a", "ä", "x".repeat(SecretName.MAX_LENGTH + 1))
            bad.mapNotNull { text -> SecretName.parseOrNull(text) } shouldBe emptyList()
            shouldThrow<IllegalArgumentException> { SecretName("a b") }
            SecretName("a") shouldNotBe SecretName("b")
            SecretName("a").hashCode() shouldBe SecretName("a").hashCode()
        }

        test("compare and show themselves") {
            val entry = KeychainEntry(service = "s", account = "a")
            entry shouldBe KeychainEntry(service = "s", account = "a")
            entry.hashCode() shouldBe KeychainEntry(service = "s", account = "a").hashCode()
            "$entry" shouldBe "KeychainEntry(service=s, account=a)"
            val written = SecretEvent.Written(name = SecretName("a"), version = 2)
            written shouldBe SecretEvent.Written(name = SecretName("a"), version = 2)
            written shouldNotBe SecretEvent.Deleted(SecretName("a"))
            "$written" shouldBe "Written(a, 2)"
            written.hashCode() shouldBe SecretEvent.Written(name = SecretName("a"), version = 2).hashCode()
            "${SecretEvent.StateChanged(VaultState.Unusable(SecretFailure.Locked))}" shouldBe
                "StateChanged(Unusable(Locked))"
            "${VaultState.Open} ${VaultState.Locked}" shouldBe "Open Locked"
            VaultState.Unusable(SecretFailure.Locked).hashCode() shouldBe SecretFailure.Locked.hashCode()
            SecretEvent.TOPIC.name.value shouldBe "kiro.secrets"
        }

        test("of a description and a report compare as well") {
            val now = Instant.fromEpochMilliseconds(0)
            val descriptions = List(size = 2) {
                SecretDescription(name = Name, version = 1, createdAt = now, changedAt = now, expiresAt = null)
            }
            descriptions.first() shouldBe descriptions.last()
            descriptions.first().hashCode() shouldBe descriptions.last().hashCode()
            "${descriptions.first()}" shouldBe "SecretDescription(name=a, version=1, expiresAt=never)"
            val reports = List(size = 2) { AuditReport(entries = 3, seals = 1, brokenAt = null) }
            reports.first() shouldBe reports.last()
            reports.first().hashCode() shouldBe reports.last().hashCode()
            "${reports.first()}" shouldBe "AuditReport(entries=3, seals=1, brokenAt=none)"
        }
    }

    context("two processes") {
        test("see what the other one wrote and lose nothing") {
            scoped { scope ->
                val studio = Studio(MemoryKeychain())
                val first = studio.started(scope)
                val second = studio.started(scope)
                val names = List(size = 10) { index -> SecretName("n$index") }
                names.forEachIndexed { index, name ->
                    val writer = listOf(first, second)[index % 2]
                    writer.vault.put(text = "v$index", name = name)
                }
                listOf(first, second).forEach { application ->
                    val texts = names.map { name -> application.vault.text(name).getOrNull() }
                    texts shouldBe List(names.size) { index -> "v$index" }
                }
                val maintenance = first.vault.maintenance
                maintenance.rotate().failureOrNull() shouldBe null
                second.vault.text(names.first()).getOrNull() shouldBe "v0"
                val _ = first.stop()
                val _ = second.stop()
            }
        }
    }
})
