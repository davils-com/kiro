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

package com.davils.kiro.ui.ai.reasoning

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.ui.ai.texts.AiTexts
import kotlin.math.ceil
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class ReasoningText(private val formats: Formats) {
    fun thoughtFor(seconds: Long): String = AiTexts.reasoning.thoughtFor(seconds = seconds).text(formats)

    override fun equals(other: Any?): Boolean = other is ReasoningText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()

    companion object {
        fun secondsOf(duration: Duration): Long {
            val seconds = ceil(duration / 1.seconds).toLong()
            return seconds.coerceAtLeast(minimumValue = 1L)
        }
    }
}
