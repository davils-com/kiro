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

package com.davils.kiro.ui.components.chart.frame

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.davils.kiro.ui.components.chart.scale.ChartFormat
import com.davils.kiro.ui.components.chart.spec.TooltipSpec
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.translation.text

private const val SEPARATOR: String = ", "

@Composable
internal fun summaryOf(target: ChartTarget): String {
    if (target.count == 0) return ComponentTexts.dataTable.empty.text()
    val first = target.tooltipOf(0)
    val last = target.tooltipOf(target.count - 1)
    val message = ComponentTexts.chart.summary(
        series = target.legend().joinToString(separator = SEPARATOR) { item -> item.label },
        points = target.count.toLong(),
        first = nameOf(first),
        last = nameOf(last),
    )
    return message.text()
}

@Composable
internal fun HoverAnnouncement(target: ChartTarget, hover: ChartHover?, spec: TooltipSpec?) {
    val announcer = LocalAnnouncer.current
    LaunchedEffect(hover?.index, hover?.isPointed) {
        val keyed = hover?.takeIf { found -> !found.isPointed }
        val text = keyed?.let { found -> spokenOf(model = target.tooltipOf(found.index), spec = spec) }
        text?.let { spoken -> announcer.announce(text = spoken, urgency = Urgency.Assertive) }
    }
}

private fun spokenOf(model: TooltipModel, spec: TooltipSpec?): String {
    val format = spec?.format ?: Double::toString
    val values = model.rows.map { row -> "${row.name} ${ChartFormat.reading(value = row.value, format = format)}" }
    return (listOfNotNull(model.label) + values).joinToString(separator = SEPARATOR)
}

private fun nameOf(model: TooltipModel): String {
    val first = model.rows.firstOrNull()
    return model.label ?: first?.name.orEmpty()
}
