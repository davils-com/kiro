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

package com.davils.kiro.ui.diagram.speech.internal

import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.model.internal.PieSlice
import com.davils.kiro.ui.diagram.texts.DiagramTexts
import kotlin.math.roundToInt

private const val THOUSAND: Double = 1000.0

internal class PieTexts(private val formats: Formats, private val model: PieModel) {
    private val total = model.slices.sumOf { slice -> slice.value }

    fun of(slice: PieSlice): String {
        val share = formats.percent(Decimal.of((slice.value / total * THOUSAND).roundToInt() / THOUSAND))
        val short = DiagramTexts.spoken.slice(label = slice.label, share = share)
        val value = formats.number(Decimal.of(slice.value))
        val long = DiagramTexts.spoken.valueSlice(label = slice.label, value = value, share = share)
        return (long.takeIf { model.isValueShown } ?: short).text(formats)
    }
}
