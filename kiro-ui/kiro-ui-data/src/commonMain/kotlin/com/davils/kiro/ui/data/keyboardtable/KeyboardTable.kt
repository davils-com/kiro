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

package com.davils.kiro.ui.data.keyboardtable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.davils.kiro.ui.components.kbd.Kbd
import com.davils.kiro.ui.components.kbd.KbdStyle
import com.davils.kiro.ui.components.kbd.KbdStyleKey
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.core.typography.textStyleOf
import com.davils.kiro.ui.data.PairMetrics
import com.davils.kiro.ui.data.PairsMeasurePolicy
import com.davils.kiro.ui.data.texts.DataTexts

private const val KEYS_STEPS: Float = 24f
private const val KEYS_FRACTION: Float = 0.5f
private const val DEFAULT_PADDING: Float = 2.5f
private const val COMPACT_PADDING: Float = 1.5f
private const val COMPACT_KEY: Float = 4.5f
private const val DEFAULT_GAP: Float = 6f
private const val COMPACT_GAP: Float = 4f

private val metricsBySize: Map<KeyboardTableSize, (Theme) -> KeyboardTableMetrics> = mapOf(
    KeyboardTableSize.Default to { theme ->
        KeyboardTableMetrics(
            text = theme.typography.scale.sm,
            padding = DEFAULT_PADDING,
            gap = DEFAULT_GAP,
            key = null,
        )
    },
    KeyboardTableSize.Compact to { theme ->
        KeyboardTableMetrics(
            text = theme.typography.scale.xs,
            padding = COMPACT_PADDING,
            gap = COMPACT_GAP,
            key = COMPACT_KEY,
        )
    },
)

/**
 * A table of keyboard shortcuts: the key caps of a shortcut in a first column and what it does in a second.
 *
 * The first column is as wide as its widest shortcut, so that the texts stand in one line. The key caps of a shortcut
 * are read as one text.
 *
 * @param modifier the modifier of the table.
 * @param size the size of the rows, the text and the key caps.
 * @param isHeaderShown whether the headings of the two columns are shown above the shortcuts.
 * @param style the look and the headings of the table.
 * @param key the key cap of one key, by default a [Kbd] with the name of the key.
 * @param content declares the shortcuts of the table.
 * @since 1.0.0
 */
@Composable
public fun KeyboardTable(
    modifier: Modifier = Modifier,
    size: KeyboardTableSize = KeyboardTableSize.Default,
    isHeaderShown: Boolean = true,
    style: KeyboardTableStyle = keyboardTableStyle(size),
    key: @Composable (name: String) -> Unit = { name -> Kbd(style = style.kbd) { Text(text = name) } },
    content: KeyboardTableScope.() -> Unit,
) {
    val entries = KeyboardTableScopeImpl().apply(content).entries
    val rows = entries.size + (1.takeIf { isHeaderShown } ?: 0)
    val metrics = metricsOf(style)
    val policy = remember(metrics, rows) { PairsMeasurePolicy(isStacked = false, metrics = metrics, count = rows) }
    Layout(
        content = {
            if (isHeaderShown) {
                Heading(text = style.keysHeader, style = style)
                Heading(text = style.descriptionHeader, style = style)
            }
            entries.forEach { entry ->
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) {},
                    horizontalArrangement = Arrangement.spacedBy(style.keyGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    entry.keys.forEach { name -> key(name) }
                }
                Cell(textStyle = style.textStyle, color = style.textColor, content = entry.description)
            }
            if (style.divider.width > Dp.Hairline) {
                repeat(rows - 1) { Box(modifier = Modifier.background(style.divider.color)) }
            }
        },
        modifier = modifier,
        measurePolicy = policy,
    )
}

@Composable
private fun Heading(text: String, style: KeyboardTableStyle) {
    Cell(textStyle = style.headStyle, color = style.headColor) {
        Text(text = text, modifier = Modifier.semantics { heading() })
    }
}

@Composable
private fun Cell(textStyle: TextStyle, color: Color, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTextStyle provides textStyle, LocalContentColor provides color) {
        Box { content() }
    }
}

private fun metricsOf(style: KeyboardTableStyle): PairMetrics = PairMetrics(
    leadWidth = style.keysWidth,
    leadFraction = style.keysFraction,
    columnGap = style.columnGap,
    stackGap = Dp.Hairline,
    rowGap = style.rowPadding * 2,
    line = style.divider.width,
    alignment = style.alignment,
)

internal fun defaultKeyboardTableStyle(theme: Theme, size: KeyboardTableSize): KeyboardTableStyle {
    val resolve = requireNotNull(metricsBySize[size]) { "No default style for the keyboard table size $size." }
    val metrics = resolve(theme)
    val kbd = theme.components.resolve(KbdStyleKey, theme).resolve(theme)
    return KeyboardTableStyle(
        textStyle = theme.textStyleOf(size = metrics.text),
        textColor = theme.colors.content.default,
        headStyle = theme.textStyleOf(size = metrics.text, weight = FontWeight.Medium),
        headColor = theme.colors.content.subtle,
        keysHeader = DataTexts.keyboardTable.keys.text(theme.formats),
        descriptionHeader = DataTexts.keyboardTable.description.text(theme.formats),
        kbd = metrics.key?.let { steps -> compact(kbd = kbd, height = theme.spacing(steps = steps)) } ?: kbd,
        keyGap = theme.spacing(steps = 1f),
        keysWidth = theme.spacing(steps = KEYS_STEPS),
        keysFraction = KEYS_FRACTION,
        columnGap = theme.spacing(steps = metrics.gap),
        rowPadding = theme.spacing(steps = metrics.padding),
        alignment = Alignment.CenterVertically,
        divider = Border(width = theme.borders.thin, color = theme.colors.stroke.default),
    )
}

private fun compact(kbd: KbdStyle, height: Dp): KbdStyle = kbd.copy(height = height, minWidth = height)
