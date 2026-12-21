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

package com.davils.kiro.ui.ai.context

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.ui.ai.texts.AiTexts
import kotlin.math.roundToInt

private const val PERCENT: Float = 100f

internal class ContextText(private val formats: Formats) {
    fun percent(fraction: Float): String {
        val whole = (fraction.coerceIn(minimumValue = 0f, maximumValue = 1f) * PERCENT).roundToInt()
        return formats.percent(Decimal.of(value = whole / PERCENT.toDouble()))
    }

    fun tokens(count: Long): String = formats.number(count)

    fun usage(used: Long, max: Long): String {
        val message = AiTexts.context.usage(used = tokens(used), max = tokens(max))
        return message.text(formats)
    }

    fun cost(money: Money): String = formats.currency(money)

    fun summary(fraction: Float, used: Long, max: Long): String {
        val message = AiTexts.context.summary(percent = percent(fraction), used = tokens(used), max = tokens(max))
        return message.text(formats)
    }

    override fun equals(other: Any?): Boolean = other is ContextText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()
}
