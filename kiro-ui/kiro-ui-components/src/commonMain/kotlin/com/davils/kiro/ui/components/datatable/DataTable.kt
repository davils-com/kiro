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

package com.davils.kiro.ui.components.datatable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.checkbox.Checkbox
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.table.TableRowScope
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.components.texts.ComponentTexts
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.accessibility.Urgency
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.IconGraphic

/**
 * Shows a page of rows in a [com.davils.kiro.ui.components.table.Table], filtered, sorted and paged by its
 * [DataTableState].
 *
 * A column with a comparator has a header button that cycles through ascending, descending and no sorting. The
 * hidden columns of the state are left out. Paging, filtering and hiding columns are controlled through [state],
 * for example by a search field and buttons around the table.
 *
 * What a row holds stays with the [key] of the row and with the key of the column: the focus, an open menu, a half
 * typed text and every value a cell remembers move along when rows come, go or change their order, and go with the row
 * when it leaves the page. A text field that is left that way, such as an
 * [com.davils.kiro.ui.components.editable.Editable], still reports its text to the callback of its own row, never to
 * that of the row that takes the place.
 *
 * @param T the type of a row.
 * @param data every row, before filtering, sorting and paging.
 * @param columns the columns of the table, in order.
 * @param key returns the stable key of a row, which the selection of [state] holds and which keeps what the cells of
 * the row remember with it.
 * @param modifier the modifier of the table.
 * @param state the sorting, filter, page, hidden columns and selection of the table.
 * @param isSelectable whether the table shows a column of checkboxes to select rows, with one in the header that
 * selects or clears every row of the page.
 * @param emptyText the text shown when no row is left on the page.
 * @param style the style of the data table.
 * @since 1.0.0
 */
@Composable
public fun <T> DataTable(
    data: List<T>,
    columns: List<DataTableColumn<T>>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    state: DataTableState<T> = rememberDataTableState(),
    isSelectable: Boolean = false,
    emptyText: String = ComponentTexts.dataTable.empty.text(),
    style: DataTableStyle = dataTableStyle(),
) {
    val view = state.view(data = data, columns = columns)
    val keys = view.rows.map(key)
    val span = view.columns.size + selectionSpanOf(isSelectable)
    val results = ComponentTexts.search.results(view.rowCount.toLong()).text()
    ResultAnnouncement(text = results, state = state)
    Table(modifier = modifier, style = style.table) {
        header {
            if (isSelectable) selectAll(keys = keys, state = state)
            view.columns.forEach { column -> head(column = column, state = state, style = style) }
        }
        view.rows.forEachIndexed { index, row ->
            val rowKey = keys[index]
            row(isSelected = rowKey in state.selected, key = rowKey) {
                if (isSelectable) {
                    cell {
                        val label = ComponentTexts.dataTable.selectRow(index + 1L).text()
                        Checkbox(
                            checked = rowKey in state.selected,
                            onCheckedChange = { state.toggleRow(rowKey) },
                            modifier = Modifier.semantics { contentDescription = label },
                        )
                    }
                }
                view.columns.forEach { column ->
                    cell(alignment = column.alignment, header = column.header, key = column.key) { column.cell(row) }
                }
            }
        }
        if (view.rows.isEmpty()) {
            row {
                cell(span = maxOf(a = span, b = 1), alignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(style.emptyHeight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(emptyText)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultAnnouncement(text: String, state: DataTableState<*>) {
    val announcer = LocalAnnouncer.current
    val asked = Pair(state.filter, state.page)
    var last by remember { mutableStateOf(asked) }
    LaunchedEffect(asked) {
        if (asked != last) announcer.announce(text = text, urgency = Urgency.Polite)
        last = asked
    }
}

private fun <T> TableRowScope.selectAll(keys: List<Any>, state: DataTableState<T>) {
    val count = keys.count { key -> key in state.selected }
    cell {
        val label = ComponentTexts.dataTable.selectAll.text()
        Checkbox(
            checked = keys.isNotEmpty() && count == keys.size,
            onCheckedChange = { state.toggleRows(keys) },
            modifier = Modifier.semantics { contentDescription = label },
            isIndeterminate = count in 1 until keys.size,
        )
    }
}

private fun <T> TableRowScope.head(column: DataTableColumn<T>, state: DataTableState<T>, style: DataTableStyle) {
    val comparator = column.comparator
    if (comparator == null) {
        cell(alignment = column.alignment, key = column.key) { Text(column.header) }
        return
    }
    cell(alignment = column.alignment, key = column.key) {
        val label = listOfNotNull(column.header, orderOf(column = column, sort = state.sort)).joinToString(", ")
        Button(
            onClick = { state.sortBy(column) },
            modifier = Modifier.semantics { contentDescription = label },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.Sm,
        ) {
            Text(column.header)
            Icon(
                icon = sortIconOf(column = column, sort = state.sort, style = style),
                placement = IconPlacement.Trailing,
            )
        }
    }
}

@Composable
private fun <T> orderOf(column: DataTableColumn<T>, sort: DataTableSort<T>?): String? {
    val active = sort?.takeIf { current -> current.column.key == column.key } ?: return null
    val texts = ComponentTexts.dataTable
    return texts.descending.text().takeIf { active.isDescending } ?: texts.ascending.text()
}

private fun <T> sortIconOf(column: DataTableColumn<T>, sort: DataTableSort<T>?, style: DataTableStyle): IconGraphic {
    val active = sort?.takeIf { current -> current.column.key == column.key }
    return active?.let { current -> style.descendingIcon.takeIf { current.isDescending } ?: style.ascendingIcon }
        ?: style.unsortedIcon
}

private fun selectionSpanOf(isSelectable: Boolean): Int {
    if (isSelectable) return 1
    return 0
}
