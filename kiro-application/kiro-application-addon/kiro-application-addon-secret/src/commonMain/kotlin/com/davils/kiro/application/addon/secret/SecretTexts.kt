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

import com.davils.kore.core.outcome.Outcome
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.SecretText
import kotlin.time.Instant

/**
 * Writes a text over the one that is there.
 *
 * @param name its name.
 * @param secret the text, which the caller keeps and destroys.
 * @param expiresAt when it ends, or `null` for never.
 * @return what was written, or why it was not.
 * @since 1.0.0
 */
public suspend fun SecretVault.write(
    name: SecretName,
    secret: SecretText,
    expiresAt: Instant? = null,
): Outcome<SecretDescription, SecretFailure> =
    secret.utf8().use { bytes -> write(name = name, secret = bytes, expiresAt = expiresAt) }

/**
 * Lends a text to [block] and destroys it afterwards.
 *
 * @param R the result of [block].
 * @param name its name.
 * @param block uses the text and does not keep it. It may use the vault.
 * @return what [block] returns, or why the text could not be read.
 * @since 1.0.0
 */
public suspend fun <R> SecretVault.read(
    name: SecretName,
    block: suspend (SecretText) -> R,
): Outcome<R, SecretFailure> = when (val found = readBytes(name, ::textOf)) {
    is Outcome.Success -> lent(found.value, block)
    is Outcome.Failure -> found
}

private suspend fun <R> lent(text: SecretText?, block: suspend (SecretText) -> R): Outcome<R, SecretFailure> {
    val found = text ?: return Outcome.Failure(SecretFailure.NotText)
    return Outcome.Success(found.use { secret -> block(secret) })
}

private fun textOf(secret: SecretBytes): SecretText? = secret.reveal { bytes ->
    try {
        val text = bytes.decodeToString(throwOnInvalidSequence = true)
        SecretText.adopt(text.toCharArray())
    } catch (_: CharacterCodingException) {
        null
    }
}
