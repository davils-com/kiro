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

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment

internal class TableRowScopeImpl : TableRowScope {
    private val collected = mutableListOf<TableCellSpec>()

    val cells: List<TableCellSpec> get() = collected.toList()

    override fun cell(
        span: Int,
        alignment: Alignment.Horizontal,
        header: String?,
        key: Any?,
        content: @Composable () -> Unit,
    ) {
        require(span >= 1) { "A table cell spans at least one column, not $span." }
        collected += TableCellSpec(
            key = key,
            span = span,
            alignment = alignment,
            header = header,
            content = content,
        )
    }
}
