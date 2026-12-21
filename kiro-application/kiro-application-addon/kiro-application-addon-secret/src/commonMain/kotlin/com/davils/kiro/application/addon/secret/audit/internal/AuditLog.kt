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
package com.davils.kiro.application.addon.secret.audit.internal

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.file.getOrThrow
import com.davils.kiro.application.addon.secret.audit.AuditConfiguration
import com.davils.kiro.application.addon.secret.audit.AuditReport
import com.davils.kore.core.failure.attempted
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.audit.AuditAction
import com.davils.krypt.core.audit.AuditEntry
import com.davils.krypt.core.audit.AuditOutcome
import com.davils.krypt.core.audit.AuditSink
import com.davils.krypt.primitive.Crypto
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val MAX_BYTES: Long = 8_388_608

private const val MAX_SUBJECT: Int = 300

private const val PARTS: Int = 5

private const val ACTION: Int = 1

private const val SUBJECT: Int = 2

private val sinkTimeout: Duration = 5.seconds

private val shown: CharRange = '!'..'~'

internal class AuditLog(
    files: FileSystem,
    crypto: Crypto,
    private val clock: Clock,
    private val configuration: AuditConfiguration,
    private val onChange: (isFailing: Boolean) -> Unit,
) {
    private val file: AuditFile = AuditFile(files)
    private val chain: AuditChain = AuditChain(crypto)
    private val writing: Mutex = Mutex()

    var isFailing: Boolean = false
        private set

    suspend fun isRecorded(action: AuditAction, subject: String, outcome: AuditOutcome): Boolean =
        isRecorded(AuditEntry(action = action, subject = subject, outcome = outcome, at = clock.now()))

    suspend fun isRecorded(entry: AuditEntry): Boolean = writing.withLock {
        val written = attempted { file.exclusively { append(bodyOf(entry)) } }
        val results = configuration.sinks.map { sink -> isTaken(sink, entry) }
        settle(written.isSuccess && results.all { isTaken -> isTaken })
    }

    suspend fun seal(key: SecretBytes): Unit = writing.withLock {
        val sealed = attempted {
            file.exclusively {
                val mac = chain.sealOf(previous = chain.hashOf(file.lastLine()), key = key)
                append("${clock.now()} ${AuditEntries.SEAL.value} $mac ${AuditOutcome.Succeeded}")
            }
        }
        val _ = settle(sealed.isSuccess)
    }

    suspend fun startOver(): Unit = writing.withLock {
        val archived = attempted { file.exclusively { if (file.size() > 0) archive() } }
        val _ = settle(archived.isSuccess)
    }

    suspend fun verify(key: SecretBytes): AuditReport = writing.withLock {
        val lines = file.exclusively { file.lines().toList() }
        var previous = AuditChain.GENESIS
        var seals = 0
        lines.forEachIndexed { index, found ->
            val line = found.getOrThrow()
            val parts = line.split(' ')
            val isLinked = parts.size == PARTS && chain.linked(line.substringBeforeLast(' '), previous) == line
            val isSeal = isLinked && parts[ACTION] == AuditEntries.SEAL.value
            val isForged = isSeal && parts[SUBJECT] != chain.sealOf(previous, key)
            val isBroken = !isLinked || isForged
            if (isBroken) return AuditReport(entries = lines.size, seals = seals, brokenAt = index + 1)
            if (isSeal) seals++
            previous = chain.hashOf(line)
        }
        AuditReport(entries = lines.size, seals = seals, brokenAt = null)
    }

    private suspend fun append(body: String) {
        if (file.size() > MAX_BYTES) archive()
        file.append(chain.linked(body = body, previous = chain.hashOf(file.lastLine())))
    }

    private suspend fun archive() {
        val now = clock.now()
        val last = chain.hashOf(file.lastLine())
        file.archive(now.toEpochMilliseconds())
        val body = "$now ${AuditEntries.CONTINUE.value} $last ${AuditOutcome.Succeeded}"
        file.append(chain.linked(body = body, previous = AuditChain.GENESIS))
    }

    private suspend fun isTaken(sink: AuditSink, entry: AuditEntry): Boolean {
        val taken = attempted {
            withTimeoutOrNull(sinkTimeout) {
                sink.record(entry)
                true
            }
        }
        return taken.getOrNull() ?: false
    }

    private fun settle(isRecorded: Boolean): Boolean {
        val isChanged = isFailing == isRecorded
        isFailing = !isRecorded
        if (isChanged) onChange(isFailing)
        return isRecorded || !configuration.isRequired
    }

    private fun bodyOf(entry: AuditEntry): String {
        val subject = entry.subject.take(MAX_SUBJECT).map { character -> character.takeIf { it in shown } ?: '_' }
        return "${entry.at} ${entry.action.value} ${subject.joinToString(separator = "")} ${entry.outcome}"
    }
}
