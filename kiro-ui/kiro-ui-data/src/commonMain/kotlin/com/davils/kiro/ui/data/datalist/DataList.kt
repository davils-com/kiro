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

package com.davils.kiro.ui.data.datalist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.data.PairMetrics
import com.davils.kiro.ui.data.PairsMeasurePolicy

private const val LABEL_STEPS: Float = 24f
private const val LABEL_FRACTION: Float = 0.4f

/**
 * The pairs of a label and a value that describe one record, such as the details of an order or of a person.
 *
 * A horizontal list sets every label beside its value, with the labels in a column of one width; a vertical list sets
 * every label above its value. A screen reader reads each label and then its value, in the order of the pairs.
 *
 * @param modifier the modifier of the list.
 * @param orientation whether a label stands beside its value or above it.
 * @param style the look of the list.
 * @param content declares the pairs of the list.
 * @since 1.0.0
 */
@Composable
public fun DataList(
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    style: DataListStyle = dataListStyle(),
    content: DataListScope.() -> Unit,
) {
    val entries = DataListScopeImpl().apply(content).entries
    val metrics = metricsOf(style)
    val isStacked = orientation == Orientation.Vertical
    val policy = remember(isStacked, metrics, entries.size) {
        PairsMeasurePolicy(isStacked = isStacked, metrics = metrics, count = entries.size)
    }
    Layout(
        content = {
            entries.forEach { entry ->
                Part(textStyle = style.labelStyle, color = style.labelColor, content = entry.label)
                Part(textStyle = style.valueStyle, color = style.valueColor, content = entry.value)
            }
            if (style.divider.width > Dp.Hairline) {
                repeat(entries.size - 1) { Box(modifier = Modifier.background(style.divider.color)) }
            }
        },
        modifier = modifier,
        measurePolicy = policy,
    )
}

private fun metricsOf(style: DataListStyle): PairMetrics = PairMetrics(
    leadWidth = style.labelWidth,
    leadFraction = style.labelFraction,
    columnGap = style.columnGap,
    stackGap = style.labelGap,
    rowGap = style.rowGap,
    line = style.divider.width,
    alignment = style.alignment,
)

@Composable
private fun Part(textStyle: TextStyle, color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTextStyle provides textStyle, LocalContentColor provides color) {
        Box { content() }
    }
}

internal fun defaultDataListStyle(theme: Theme): DataListStyle {
    val sm = theme.typography.scale.sm
    return DataListStyle(
        labelStyle = theme.textStyleOf(size = sm),
        labelColor = theme.colors.content.subtle,
        valueStyle = theme.textStyleOf(size = sm),
        valueColor = theme.colors.content.strong,
        labelWidth = theme.spacing(steps = LABEL_STEPS),
        labelFraction = LABEL_FRACTION,
        columnGap = theme.spacing(steps = 4f),
        labelGap = theme.spacing(steps = 1f),
        rowGap = theme.spacing(steps = 3f),
        alignment = Alignment.Top,
        divider = Border(width = Dp.Hairline, color = theme.colors.stroke.default),
    )
}
