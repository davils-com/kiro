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

package com.davils.kiro.ui.data.typetable

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.accessibility.scaledWithText
import com.davils.kiro.ui.data.PairMetrics
import com.davils.kiro.ui.data.PairsMeasurePolicy
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle

@Composable
internal fun TypeIndicator(isExpanded: Boolean, style: TypeTableStyle) {
    val turn by animateFloatAsState(
        targetValue = style.indicatorTurn.takeIf { isExpanded } ?: 0f,
        animationSpec = style.indicatorAnimation,
    )
    Icon(
        icon = style.indicatorIcon,
        contentDescription = null,
        modifier = Modifier.graphicsLayer { rotationZ = turn },
        style = IconStyle(size = style.indicatorSize.scaledWithText(), color = style.indicatorColor),
    )
}

@Composable
internal fun TypeDetails(entry: TypeEntry, style: TypeTableStyle) {
    val facts = listOf(
        style.typeLabel to entry.type,
        style.defaultLabel to entry.defaultValue,
        style.returnsLabel to entry.returns,
    ).filter { fact -> fact.second.isNotEmpty() }
    val hasParameters = entry.parameters.isNotEmpty()
    val count = facts.size + (1.takeIf { hasParameters } ?: 0)
    val metrics = PairMetrics(
        leadWidth = style.labelWidth,
        leadFraction = style.labelFraction,
        columnGap = style.columnGap,
        stackGap = Dp.Hairline,
        rowGap = style.detailsGap,
        line = Dp.Hairline,
        alignment = Alignment.Top,
    )
    val policy = remember(metrics, count) { PairsMeasurePolicy(isStacked = false, metrics = metrics, count = count) }
    Column(
        modifier = Modifier.fillMaxWidth().background(style.detailsContainer).padding(style.detailsPadding),
        verticalArrangement = Arrangement.spacedBy(style.detailsGap),
    ) {
        if (entry.description.isNotEmpty()) {
            Text(text = entry.description, style = style.descriptionStyle, color = style.descriptionColor)
        }
        Layout(
            content = {
                facts.forEach { (label, value) ->
                    Label(text = label, style = style)
                    Box { Text(text = value, style = style.valueStyle, color = style.valueColor) }
                }
                if (hasParameters) {
                    Label(text = style.parametersLabel, style = style)
                    Parameters(parameters = entry.parameters, style = style)
                }
            },
            measurePolicy = policy,
        )
    }
}

@Composable
private fun Label(text: String, style: TypeTableStyle) {
    Box { Text(text = text, style = style.labelStyle, color = style.labelColor) }
}

@Composable
private fun Parameters(parameters: List<TypeParameter>, style: TypeTableStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(style.detailsGap)) {
        parameters.forEach { parameter ->
            Column {
                Text(text = parameter.name, style = style.valueStyle, color = style.valueColor)
                Text(text = parameter.description, style = style.descriptionStyle, color = style.descriptionColor)
            }
        }
    }
}
