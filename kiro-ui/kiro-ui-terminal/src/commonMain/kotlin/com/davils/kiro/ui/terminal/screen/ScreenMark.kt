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

package com.davils.kiro.ui.terminal.screen

import androidx.compose.runtime.Immutable

/**
 * Cells of one line that are marked, such as selected ones.
 *
 * @property row the line on the screen, from 0.
 * @property columns the cells.
 * @property kind what the mark says.
 * @since 1.0.0
 */
@Immutable
public class ScreenMark(
    public val row: Int,
    public val columns: IntRange,
    public val kind: ScreenMarkKind,
) {
    override fun equals(other: Any?): Boolean =
        other is ScreenMark && row == other.row && columns == other.columns && kind == other.kind

    override fun hashCode(): Int = listOf(row, columns, kind).hashCode()

    override fun toString(): String = "ScreenMark(row=$row, columns=$columns, kind=$kind)"
}
