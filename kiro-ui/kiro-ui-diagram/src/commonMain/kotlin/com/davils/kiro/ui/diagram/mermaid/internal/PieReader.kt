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

package com.davils.kiro.ui.diagram.mermaid.internal

import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.ui.diagram.Limits
import com.davils.kiro.ui.diagram.model.internal.PieModel
import com.davils.kiro.ui.diagram.model.internal.PieSlice
import com.davils.kore.core.ShortestDecimal

private const val TITLE: String = "title "
private const val SHOW: String = "showData"

internal class PieReader(private val problem: Problem) {
    var title: String? = null
        private set

    fun read(header: Statement, body: List<Statement>): PieModel? {
        val isValueShown = header.rest.startsWith(SHOW)
        titleOf(header.rest.removePrefix(SHOW).trim())
        val [titles, lines] = body.partition { line -> line.text.startsWith(TITLE) }
        titles.forEach { line -> titleOf(line.text) }
        if (lines.isEmpty()) problem.incomplete(header.position)
        if (lines.size > Limits.NODES) problem.tooComplex(header.position)
        val shown = lines.takeIf { problem.isNone }.orEmpty()
        val slices = shown.map(::sliceOf)
        return PieModel(slices = slices, isValueShown = isValueShown).takeIf { problem.isNone }
    }

    private fun titleOf(text: String) {
        if (text.startsWith(TITLE)) title = Labels.clean(text.removePrefix(TITLE))
    }

    private fun sliceOf(line: Statement): PieSlice {
        val number = line.text.substringAfterLast(delimiter = ':', missingDelimiterValue = "")
        val value = number.trim().toDoubleOrNull()
        val label = Labels.clean(line.text.substringBeforeLast(':'))
        val isValue = value != null && value.isFinite() && value > 0 && isNumber(value)
        if (!isValue || label.isEmpty()) problem.unexpected(line.position)
        return PieSlice(label = label, value = value ?: 0.0)
    }

    private fun isNumber(value: Double): Boolean = Decimal.ofOrNull(ShortestDecimal.of(value).toString()) != null
}
