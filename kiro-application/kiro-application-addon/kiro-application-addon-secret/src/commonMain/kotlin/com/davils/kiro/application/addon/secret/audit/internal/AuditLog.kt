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
@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.secret.audit.internal

import com.davils.katalog.core.FileSystem
import com.davils.kiro.application.addon.secret.audit.AuditConfiguration
import com.davils.kiro.application.addon.secret.audit.AuditReport
import com.davils.kiro.application.core.patience.Patience
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.failure.attempted
import com.davils.krypt.core.SecretBytes
import com.davils.krypt.core.audit.AuditAction
import com.davils.krypt.core.audit.AuditEntry
import com.davils.krypt.core.audit.AuditOutcome
import com.davils.krypt.core.audit.AuditSink
import com.davils.krypt.primitive.Crypto
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val MAX_BYTES: Long = 8_388_608

private const val MAX_SUBJECT: Int = 300

private val sinkTimeout: Duration = 5.seconds

private val shown: CharRange = '!'..'~'

internal class AuditLog(
    files: FileSystem,
    crypto: Crypto,
    private val clock: Clock,
    private val configuration: AuditConfiguration,
    private val onChange: (isFailing: Boolean) -> Unit,
    private val onTorn: () -> Unit,
) {
    private val file: AuditFile = AuditFile(files)
    private val chain: AuditChain = AuditChain(crypto)
    private val trail: AuditTrail = AuditTrail(file, chain)
    private val writing: Mutex = Mutex()
    private val sinks: Map<AuditSink, Patience> = configuration.sinks.associateWith { Patience() }

    var isFailing: Boolean = false
        private set

    var isTorn: Boolean = false
        private set

    suspend fun isRecorded(action: AuditAction, subject: String, outcome: AuditOutcome): Boolean =
        isRecorded(AuditEntry(action = action, subject = subject, outcome = outcome, at = clock.now()))

    suspend fun isRecorded(entry: AuditEntry): Boolean = writing.withLock {
        val written = attempted { file.exclusively { append(bodyOf(entry)) } }
        val results = sinks.map { [sink, patience] -> isTaken(sink, patience, entry) }
        settle(written.isSuccess && results.all { isTaken -> isTaken })
    }

    suspend fun head(): String? = writing.withLock {
        val found = attempted { file.exclusively { chain.hashOf(file.lastLine()) } }
        val _ = settle(found.isSuccess)
        found.getOrNull()
    }

    suspend fun seal(key: SecretBytes, anchor: AuditAnchor?): AuditAnchor? = writing.withLock {
        val sealed = attempted { file.exclusively { sealed(key, anchor) } }
        val _ = settle(sealed.isSuccess)
        sealed.getOrNull()
    }

    suspend fun startOver(): Unit = writing.withLock {
        val archived = attempted { file.exclusively { archive() } }
        val _ = settle(archived.isSuccess)
        isTorn = false
    }

    suspend fun verify(key: SecretBytes, anchor: AuditAnchor?): AuditReport =
        writing.withLock { file.exclusively { trail.report(key, anchor) } }

    private suspend fun sealed(key: SecretBytes, anchor: AuditAnchor?): AuditAnchor? {
        val isWhole = anchor?.let { known -> trail.isWhole(known) } ?: true
        val mac = chain.sealOf(previous = chain.hashOf(file.lastLine()), key = key)
        append("${clock.now()} ${AuditEntries.SEAL.value} $mac ${AuditOutcome.Succeeded}")
        if (!isWhole) return torn()
        isTorn = false
        return AuditAnchor(start = anchor?.start, seal = chain.hashOf(file.lastLine()))
    }

    private fun torn(): AuditAnchor? {
        if (!isTorn) onTorn()
        isTorn = true
        return null
    }

    private suspend fun append(body: String) {
        if (file.size() > MAX_BYTES) archive()
        if (file.size() == 0L) continued()
        file.append(chain.linked(body = body, previous = chain.hashOf(file.lastLine())))
    }

    private suspend fun archive() {
        val now = clock.now()
        if (file.size() > 0) file.archive(file.archiveOf(now.toEpochMilliseconds()))
        continued()
    }

    private suspend fun continued() {
        val name = file.archives().firstOrNull() ?: return
        val origin = AuditOrigin(hash = chain.hashOf(file.lastLine(name)), name = name)
        val body = "${clock.now()} ${AuditEntries.CONTINUE.value} $origin ${AuditOutcome.Succeeded}"
        file.append(chain.linked(body = body, previous = AuditChain.GENESIS))
    }

    private suspend fun isTaken(sink: AuditSink, patience: Patience, entry: AuditEntry): Boolean =
        patience.wait(sinkTimeout) { sink.record(entry) }?.isSuccess == true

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
