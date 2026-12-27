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
package com.davils.kiro.application.addon.secret.guard.internal

import com.davils.kiro.application.addon.secret.Limits
import com.davils.kiro.application.addon.secret.Protection
import com.davils.kiro.application.addon.secret.SecretFailure
import com.davils.kiro.application.addon.secret.document.internal.ByteReader
import com.davils.kiro.application.addon.secret.document.internal.ByteWriter
import com.davils.kiro.application.addon.secret.document.internal.VaultHeader
import com.davils.kiro.application.addon.secret.internal.refuse
import com.davils.kiro.application.core.passphrase.PassphraseAnswer
import com.davils.kiro.application.core.passphrase.PassphrasePrompt
import com.davils.kiro.application.core.passphrase.PassphrasePurpose
import com.davils.kiro.application.core.passphrase.PassphraseRequest
import com.davils.kore.core.failure.attempted
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.SecretText
import com.davils.krypt.keyset.kms.KeyManagementService
import com.davils.krypt.primitive.Crypto
import kotlinx.coroutines.delay
import kotlinx.io.bytestring.ByteString
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val SALT_BYTES: Int = 32

private const val ITERATIONS: Int = 1_200_000

private const val MAX_ATTEMPTS: Int = 5

private val acceptedIterations: IntRange = 600_000..5_000_000

private val firstWait: Duration = 1.seconds

internal class PassphraseGuard(
    private val prompt: PassphrasePrompt,
    private val crypto: Crypto,
    private val minimumLength: Int,
) : KeyGuard {
    private var failures: Int = 0

    override val protection: Protection get() = Protection.Passphrase

    override val isRenewable: Boolean get() = false

    override suspend fun isKnown(): Boolean = false

    override suspend fun create(vaultId: ByteString): Guarded {
        val parameters = parametersOf(crypto.environment.random.bytes(SALT_BYTES))
        repeat(MAX_ATTEMPTS) { attempt ->
            val passphrase = asked(PassphrasePurpose.Create, attempt + 1)
            val isLong = passphrase.length in minimumLength..Limits.LONGEST_PASSPHRASE
            val created = passphrase.use { text -> text.takeIf { isLong }?.let { found -> derived(found, parameters) } }
            if (created != null) return created
        }
        refuse(SecretFailure.Denied)
    }

    override suspend fun open(
        header: VaultHeader,
        isHeld: Boolean,
        isOpening: suspend (KeyManagementService) -> Boolean,
    ): Guarded {
        val parameters = header.parameters
        val _ = derivationOf(parameters)
        repeat(MAX_ATTEMPTS) { attempt ->
            if (failures > 0) delay(firstWait * (1 shl minOf(a = failures, b = MAX_ATTEMPTS) - 1))
            val passphrase = asked(PassphrasePurpose.Unlock, attempt + 1)
            val opened = passphrase.use { text -> derived(text, parameters) }
            val right = opened?.takeIf { found -> isOpening(found.service) }
            if (right != null) {
                failures = 0
                return right
            }
            opened?.wipe()
            failures++
        }
        refuse(SecretFailure.Denied)
    }

    private suspend fun asked(purpose: PassphrasePurpose, attempt: Int): SecretText {
        val request = PassphraseRequest(purpose = purpose, minimumLength = minimumLength, attempt = attempt)
        val asked = attempted { prompt.ask(request) }
        return when (val answer = asked.getOrNull()) {
            is PassphraseAnswer.Given -> SecretText.adopt(answer.characters)
            PassphraseAnswer.Cancelled -> refuse(SecretFailure.Denied)
            PassphraseAnswer.Unavailable, null -> refuse(SecretFailure.NoPrompt)
        }
    }

    private suspend fun derived(passphrase: SecretText, parameters: ByteString): Guarded? {
        val [salt, iterations] = derivationOf(parameters)
        val bytes = attempted { keyOf(passphrase, salt, iterations) }.getOrNull()
        return bytes?.use { secret ->
            val root = RootKey.of(secret, crypto)
            Guarded(service = root.service, parameters = parameters, key = root.key)
        }
    }

    private fun derivationOf(parameters: ByteString): Pair<ByteString, Int> {
        val reader = ByteReader(parameters.toByteArray())
        val salt = reader.raw(SALT_BYTES)
        val iterations = reader.int()
        val isSound = reader.isAtEnd && iterations in acceptedIterations
        if (!isSound) refuse(SecretFailure.Damaged)
        return salt to iterations
    }

    private suspend fun keyOf(passphrase: SecretText, salt: ByteString, iterations: Int): SecretBytes =
        crypto.derivations.pbkdf2(
            password = passphrase,
            salt = salt,
            iterations = iterations,
            length = RootKey.BYTES,
        )

    private fun parametersOf(salt: ByteArray): ByteString {
        val writer = ByteWriter()
        writer.raw(salt)
        writer.int(ITERATIONS)
        return writer.written()
    }
}
