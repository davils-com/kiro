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

package com.davils.kiro.application.addon.job.internal

import kotlin.time.Instant

internal class RunMark(val scheduledAt: Instant?, val attempt: Int) {
    val text: String get() = "$attempt${SEPARATOR}${scheduledAt ?: UNKNOWN}"

    override fun toString(): String = "RunMark(attempt=$attempt)"

    companion object {
        private const val SEPARATOR: Char = ' '

        private const val UNKNOWN: String = "unknown"

        const val MAX_LENGTH: Long = 128L

        fun parse(text: String): RunMark {
            val attempt = text.substringBefore(SEPARATOR).toIntOrNull()
            val scheduledAt = Instant.parseOrNull(text.substringAfter(SEPARATOR))
            return RunMark(scheduledAt, attempt = attempt ?: 1)
        }
    }
}
