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

internal class AuditChapter(
    val name: String,
    val lines: Int,
    val entries: Int,
    val seals: Int,
    val brokenAt: Int?,
    val last: String,
    val origin: AuditOrigin?,
    val isFirst: Boolean,
) {
    fun followedBy(origin: AuditOrigin): AuditChapter {
        val end = maxOf(a = lines, b = 1)
        return AuditChapter(
            name = name,
            lines = lines,
            entries = entries,
            seals = seals,
            brokenAt = brokenAt ?: end.takeIf { last != origin.hash },
            last = last,
            origin = this.origin,
            isFirst = isFirst,
        )
    }
}
