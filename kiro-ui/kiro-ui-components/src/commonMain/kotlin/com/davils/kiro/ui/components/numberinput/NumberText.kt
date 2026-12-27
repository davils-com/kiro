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

package com.davils.kiro.ui.components.numberinput

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal

private const val POINT: String = "."

internal class NumberText(private val formats: Formats) {
    private val signs: NumberSigns by lazy { NumberSigns.of(formats) }

    fun format(value: Double): String {
        val shown = value.takeUnless { number -> number == 0.0 } ?: 0.0
        val written = Decimal.ofOrNull("$shown")?.toString() ?: "$shown"
        return shortened(written).replace(oldValue = POINT, newValue = signs.decimal)
    }

    fun parse(text: String): Double? = NumberReader(signs).read(text)

    override fun equals(other: Any?): Boolean = other is NumberText && formats == other.formats

    override fun hashCode(): Int = formats.hashCode()

    private fun shortened(written: String): String {
        if (POINT !in written || written.any(Char::isLetter)) return written
        return written.trimEnd('0').removeSuffix(POINT)
    }
}
