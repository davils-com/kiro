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

package com.davils.kiro.ui.components.table

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.scrollarea.ScrollDirection
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.content.LocalContentColor
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.layout.boundedNaturalSize
import com.davils.kiro.ui.core.translation.text

private const val MAX_COLUMNS: Float = 1_000f

/**
 * Shows rows of cells in columns, with an optional caption below them.
 *
 * Each column is as wide as its widest cell; when the table is narrower than the space it gets, the columns grow in
 * proportion to fill it, and when it is wider, it scrolls horizontally: by the wheel, by its scrollbar and, once the
 * Tab key stopped at it, by the arrows. The rows are shown in the order they are declared, separated by lines.
 *
 * @param modifier the modifier of the table.
 * @param style the style of the table.
 * @param content declares the header, body and footer rows and the caption of the table.
 * @since 1.0.0
 */
@Composable
public fun Table(modifier: Modifier = Modifier, style: TableStyle = tableStyle(), content: TableScope.() -> Unit) {
    val scope = TableScopeImpl().apply(content)
    val rows = scope.rows
    val headHeight = with(LocalDensity.current) { style.headHeight.roundToPx() }
    val bodies = rows.indices.filter { index -> rows[index].kind == TableRowKind.Body }
    val keys = itemKeysOf(rows.map { row -> row.id })
    val extents = remember { mutableStateMapOf<ItemKey, IntSize>() }
    SideEffect { extents.keys.retainAll(keys.toSet()) }
    val minimums = rows.map { row -> headHeight.takeIf { row.kind == TableRowKind.Head } ?: 0 }
    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val viewport = maxWidth.takeIf { constraints.hasBoundedWidth } ?: 0.dp
            CompositionLocalProvider(LocalTextStyle provides style.textStyle) {
                ScrollArea(
                    modifier = Modifier.fillMaxWidth(),
                    direction = ScrollDirection.Horizontal,
                    label = scope.caption ?: style.label,
                ) {
                    Layout(
                        content = {
                            rows.forEachIndexed { index, row ->
                                key(keys[index]) {
                                    TableRowContent(
                                        index = index,
                                        row = row,
                                        style = style,
                                        place = placeOf(index = index, bodies = bodies),
                                        extent = { extents[keys[index]] },
                                    )
                                }
                            }
                        },
                        modifier = Modifier.widthIn(min = viewport).semantics { isTraversalGroup = true },
                        measurePolicy = TableMeasurePolicy(keys = keys, minRowHeights = minimums, extents = extents),
                    )
                }
            }
        }
        scope.caption?.let { caption ->
            Text(
                text = caption,
                modifier = Modifier.fillMaxWidth().padding(top = style.captionSpacing),
                style = style.captionStyle.copy(textAlign = TextAlign.Center),
                color = style.captionColor,
            )
        }
    }
}

@Composable
private fun TableRowContent(index: Int, row: TableRowSpec, style: TableStyle, place: String?, extent: () -> IntSize?) {
    TableRowBackground(index = index, row = row, style = style, place = place, extent = extent)
    val starts = row.cells.runningFold(0) { column, cell -> column + cell.span }
    val keys = itemKeysOf(row.cells.map { cell -> cell.key })
    row.cells.forEachIndexed { position, cell ->
        key(keys[position]) {
            Box(
                modifier = Modifier
                    .layoutId(TableSlot.Cell(row = index, column = starts[position], span = cell.span))
                    .headed(cell = cell, order = orderOf(row = index, column = starts[position]))
                    .boundedNaturalSize()
                    .padding(
                        horizontal = horizontalPaddingOf(row = row, style = style),
                        vertical = verticalPaddingOf(row, style),
                    ),
                contentAlignment = alignmentOf(cell.alignment),
            ) {
                CompositionLocalProvider(
                    LocalTextStyle provides textStyleOf(row = row, style = style),
                    LocalContentColor provides contentColorOf(
                        row = row,
                        style = style,
                        current = LocalContentColor.current,
                    ),
                    content = cell.content,
                )
            }
        }
    }
}

@Composable
private fun placeOf(index: Int, bodies: List<Int>): String? {
    val position = bodies.indexOf(index).takeIf { found -> found >= 0 } ?: return null
    return ComponentTexts.dataTable.row(row = position + 1L, total = bodies.size.toLong()).text()
}

private fun Modifier.headed(cell: TableCellSpec, order: Float): Modifier {
    val header = cell.header ?: return semantics { traversalIndex = order }
    return semantics(mergeDescendants = true) {
        traversalIndex = order
        text = AnnotatedString(header)
    }
}

internal fun orderOf(row: Int, column: Int): Float = row + (column + 1f) / MAX_COLUMNS

private fun horizontalPaddingOf(row: TableRowSpec, style: TableStyle): Dp {
    if (row.kind == TableRowKind.Head) return style.headPadding
    return style.cellPadding
}

private fun verticalPaddingOf(row: TableRowSpec, style: TableStyle): Dp {
    if (row.kind == TableRowKind.Head) return 0.dp
    return style.cellPadding
}

private fun textStyleOf(row: TableRowSpec, style: TableStyle): TextStyle = when (row.kind) {
    TableRowKind.Head -> style.headTextStyle
    TableRowKind.Body -> style.textStyle
    TableRowKind.Foot -> style.footerTextStyle
}

private fun contentColorOf(row: TableRowSpec, style: TableStyle, current: Color): Color =
    style.headColor.takeIf { row.kind == TableRowKind.Head } ?: current

private val alignments: Map<Alignment.Horizontal, Alignment> = mapOf(
    Alignment.End to Alignment.CenterEnd,
    Alignment.CenterHorizontally to Alignment.Center,
)

private fun alignmentOf(horizontal: Alignment.Horizontal): Alignment = alignments[horizontal] ?: Alignment.CenterStart
