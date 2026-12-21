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

package com.davils.kiro.ui.code.primitive

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.code.texts.CodeTexts
import kotlin.time.Duration

private const val MILLIS_PER_SECOND: Long = 1_000L
private const val FRACTION_DIGITS: Int = 2

internal fun durationTextOf(duration: Duration, formats: Formats): String {
    val millis = duration.inWholeMilliseconds.coerceAtLeast(minimumValue = 0L)
    if (millis < MILLIS_PER_SECOND) return CodeTexts.duration.milliseconds(count = millis).text(formats)
    val seconds = Decimal.of(value = millis.toDouble() / MILLIS_PER_SECOND)
    return CodeTexts.duration.seconds(seconds = seconds.rounded(scale = FRACTION_DIGITS)).text(formats)
}
