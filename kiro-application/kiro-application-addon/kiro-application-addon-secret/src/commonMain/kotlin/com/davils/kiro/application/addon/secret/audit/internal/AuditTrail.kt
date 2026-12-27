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

import com.davils.katalog.core.file.FileFailure
import com.davils.katalog.core.file.FileResult
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.kiro.application.addon.secret.audit.AuditReport
import com.davils.krypt.core.SecretBytes
import kotlinx.coroutines.flow.firstOrNull

internal class AuditTrail(private val file: AuditFile, private val chain: AuditChain) {
    suspend fun isWhole(anchor: AuditAnchor): Boolean {
        val recent = gathered(name = AuditFile.CURRENT, since = anchor.last, key = null, later = emptyList())
        val isSound = recent.missing == null && recent.chapters.all { chapter -> chapter.brokenAt == null }
        val told = setOfNotNull(anchor.told) - setOfNotNull(anchor.seal)
        return isSound && isHolding(anchor.start, told)
    }

    suspend fun report(key: SecretBytes, anchor: AuditAnchor?): AuditReport {
        val found = gathered(name = AuditFile.CURRENT, since = anchor?.start, key = key, later = emptyList())
        val broken = found.chapters.firstOrNull { chapter -> chapter.brokenAt != null }
        val isSealed = anchor?.seals.orEmpty().all { seal -> isHolding(found.chapters, seal) }
        return AuditReport(
            entries = found.chapters.sumOf { chapter -> chapter.entries },
            seals = found.chapters.sumOf { chapter -> chapter.seals },
            brokenAt = broken?.brokenAt,
            brokenIn = broken?.name ?: found.missing ?: AuditFile.CURRENT.takeUnless { isSealed },
        )
    }

    private suspend fun isHolding(start: String?, seals: Set<String>): Boolean {
        if (seals.isEmpty()) return true
        val found = gathered(name = AuditFile.CURRENT, since = start, key = null, later = emptyList())
        return seals.all { seal -> isHolding(found.chapters, seal) }
    }

    private suspend fun isHolding(chapters: List<AuditChapter>, hash: String): Boolean =
        chapters.any { chapter -> isIn(chapter.name, hash) }

    private suspend fun isIn(name: String, hash: String): Boolean {
        val line = file.lines(name).firstOrNull { found -> found.getOrNull()?.endsWith(" $hash") ?: false }
        return line != null
    }

    private tailrec suspend fun gathered(
        name: String,
        since: String?,
        key: SecretBytes?,
        later: List<AuditChapter>,
    ): AuditChapters {
        val reached = since?.takeIf { hash -> hash != AuditChain.GENESIS && isIn(name, hash) }
        val read = chapterOf(name = name, since = reached, key = key)
        val next = later.firstOrNull()?.origin
        val chapters = listOf(next?.let(read::followedBy) ?: read) + later
        val origin = read.origin
        val isRoot = since == null || since == AuditChain.GENESIS
        val isComplete = reached != null || (isRoot && origin == null) || (since == null && read.isFirst)
        val before = origin?.takeUnless { isComplete }?.let { found -> archiveOf(found) }
        val missing = origin?.name ?: name
        if (before == null) return AuditChapters(chapters, missing.takeUnless { isComplete })
        return gathered(name = before, since = since, key = key, later = chapters)
    }

    private suspend fun archiveOf(origin: AuditOrigin): String? {
        val archives = file.archives()
        val named = origin.name?.takeIf { name -> name in archives }
        val candidates = archives.takeIf { origin.name == null }.orEmpty()
        return named ?: candidates.firstOrNull { name -> chain.hashOf(file.lastLine(name)) == origin.hash }
    }

    private suspend fun chapterOf(name: String, since: String?, key: SecretBytes?): AuditChapter {
        val reader = AuditReader(chain = chain, key = key, since = since)
        file.lines(name).collect { found -> reader.take(lineOf(found)) }
        return reader.chapterOf(name)
    }

    private fun lineOf(found: FileResult<String>): String {
        val isTooLong = (found as? FileResult.Failure)?.failure is FileFailure.LimitExceeded
        return "".takeIf { isTooLong } ?: found.getOrThrow()
    }
}
