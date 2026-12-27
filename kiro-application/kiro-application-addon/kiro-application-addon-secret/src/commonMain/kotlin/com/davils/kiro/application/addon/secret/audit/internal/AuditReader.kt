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

import com.davils.krypt.core.SecretBytes

private const val PARTS: Int = 5

private const val ACTION: Int = 1

private const val SUBJECT: Int = 2

private const val OUTCOME: Int = 3

internal class AuditReader(private val chain: AuditChain, private val key: SecretBytes?, private val since: String?) {
    private var isReached: Boolean = since == null
    private var previous: String = AuditChain.GENESIS
    private var number: Int = 0
    private var entries: Int = 0
    private var seals: Int = 0
    private var brokenAt: Int? = null
    private var origin: AuditOrigin? = null
    private var isFirst: Boolean = false

    suspend fun take(line: String) {
        number++
        if (isReached) check(line)
        previous = chain.hashOf(line)
        isReached = isReached || previous == since
    }

    fun chapterOf(name: String): AuditChapter = AuditChapter(
        name = name,
        lines = number,
        entries = entries,
        seals = seals,
        brokenAt = brokenAt,
        last = previous,
        origin = origin,
        isFirst = isFirst,
    )

    private suspend fun check(line: String) {
        entries++
        val parts = line.split(' ')
        val isLinked = parts.size == PARTS && chain.linked(line.substringBeforeLast(' '), previous) == line
        val isSeal = isLinked && parts[ACTION] == AuditEntries.SEAL.value
        val isForged = isSeal && key?.let { found -> parts[SUBJECT] != chain.sealOf(previous, found) } ?: false
        val isBroken = !isLinked || isForged
        if (isBroken && brokenAt == null) brokenAt = number
        if (isSeal && !isForged) seals++
        if (isLinked) note(parts)
    }

    private fun note(parts: List<String>) {
        val isContinued = number == 1 && parts[ACTION] == AuditEntries.CONTINUE.value
        if (isContinued) origin = AuditOrigin.of(parts[SUBJECT])
        val isReset = parts[ACTION] == AuditEntries.RESET.value && parts[OUTCOME] == SUCCEEDED
        isFirst = isFirst || isReset
    }

    private companion object {
        const val SUCCEEDED: String = "Succeeded"
    }
}
