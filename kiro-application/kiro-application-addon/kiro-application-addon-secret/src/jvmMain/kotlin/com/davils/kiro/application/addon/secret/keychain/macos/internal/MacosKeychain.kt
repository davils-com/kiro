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
package com.davils.kiro.application.addon.secret.keychain.macos.internal

import com.davils.kiro.application.addon.secret.keychain.Keychain
import com.davils.kiro.application.addon.secret.keychain.KeychainEntry
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val absent: Set<Int> = setOf(ItemStatus.NOT_AVAILABLE, ItemStatus.NO_DEFAULT)

private val denied: Set<Int> = setOf(ItemStatus.CANCELLED, ItemStatus.WRONG_PASSWORD)

private val elsewhere: Set<Int> = setOf(ItemStatus.NO_ENTITLEMENT, ItemStatus.NOT_FOUND)

private val gone: Set<Int> = setOf(ItemStatus.SUCCESS, ItemStatus.NOT_FOUND)

private val unanswered: Outcome<Nothing, KeychainFailure> = Outcome.Failure(KeychainFailure.Unavailable)

internal class MacosKeychain(
    private val items: KeychainItems,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : Keychain {
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + dispatcher)

    override suspend fun load(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> {
        val asked = scope.async { attempted { found(entry) }.getOrElse { _ -> unanswered } }
        var isTaken = false
        try {
            val answer = asked.await()
            isTaken = true
            return answer
        } finally {
            if (!isTaken) discard(asked)
        }
    }

    override suspend fun store(entry: KeychainEntry, secret: SecretBytes): Outcome<Unit, KeychainFailure> = answering {
        val status = secret.reveal { value ->
            val protected = written(entry, value, isProtected = true)
            val isRefused = protected == ItemStatus.NO_ENTITLEMENT
            protected.takeUnless { isRefused } ?: written(entry, value, isProtected = false)
        }
        Outcome.Success(Unit).takeIf { status == ItemStatus.SUCCESS } ?: refused(status)
    }

    override suspend fun delete(entry: KeychainEntry): Outcome<Unit, KeychainFailure> = answering {
        val protected = items.delete(entry = entry, isProtected = true)
        val status = items.delete(entry = entry, isProtected = false)
        val failed = listOf(protected, status).firstOrNull { found -> found !in gone + ItemStatus.NO_ENTITLEMENT }
        failed?.let(::refused) ?: Outcome.Success(Unit)
    }

    override fun toString(): String = "MacosKeychain"

    private fun found(entry: KeychainEntry): Outcome<SecretBytes?, KeychainFailure> {
        val protected = items.read(entry = entry, isProtected = true)
        val found = protected.takeUnless { answer -> answer.status in elsewhere }
            ?: items.read(entry = entry, isProtected = false)
        val isFine = found.status in gone
        return Outcome.Success(found.value?.let(SecretBytes::adopt)).takeIf { isFine } ?: refused(found.status)
    }

    private fun discard(asked: Deferred<Outcome<SecretBytes?, KeychainFailure>>) {
        val _ = scope.launch {
            val late = asked.await()
            late.getOrNull()?.destroy()
        }
    }

    private fun written(entry: KeychainEntry, value: ByteArray, isProtected: Boolean): Int {
        val status = items.update(entry = entry, value = value, isProtected = isProtected)
        if (status != ItemStatus.NOT_FOUND) return status
        return items.add(entry = entry, value = value, isProtected = isProtected)
    }

    private fun refused(status: Int): Outcome<Nothing, KeychainFailure> {
        val known = KeychainFailure.Absent.takeIf { status in absent }
            ?: KeychainFailure.Denied.takeIf { status in denied }
            ?: KeychainFailure.Locked.takeIf { status == ItemStatus.NO_INTERACTION }
        return Outcome.Failure(known ?: KeychainFailure.Unavailable)
    }

    private suspend fun <T> answering(block: () -> Outcome<T, KeychainFailure>): Outcome<T, KeychainFailure> =
        withContext(dispatcher) {
            val answer = attempted { block() }
            answer.getOrElse { _ -> unanswered }
        }
}
