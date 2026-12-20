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

package com.davils.kiro.ui.core.accessibility.internal

import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.Urgency
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private val REPEAT: Duration = 500.milliseconds

internal class CoalescingAnnouncer(
    private val announcer: Announcer,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) : Announcer {
    private var last: Pair<String, TimeMark>? = null

    override fun announce(text: String, urgency: Urgency) {
        if (text.isBlank() || isRepeated(text)) return
        last = text to timeSource.markNow()
        announcer.announce(text = text, urgency = urgency)
    }

    override fun toString(): String = "Announcer"

    private fun isRepeated(text: String): Boolean {
        val [said, mark] = last ?: return false
        return said == text && mark.elapsedNow() < REPEAT
    }
}
