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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.terminal.screen.CellLook
import com.davils.kiro.ui.terminal.screen.ScreenBadge
import com.davils.kiro.ui.terminal.screen.ScreenBadgeKind
import com.davils.kiro.ui.terminal.screen.ScreenCursor
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.view.TerminalView
import com.davils.kiro.ui.terminal.view.TerminalViewState

private const val GREEN: Int = 2

private const val COLUMNS: Int = 64

private const val PROMPT: String = "~/kiro \uE0A0 develop \u276F "

@Composable
internal fun TerminalViewDemo() {
    val colors = TerminalColors.of(theme.colors)
    val state = remember(colors) { TerminalViewState(screenOf(colors)) }
    TerminalView(state = state, input = SilentInput, modifier = Modifier.size(width = 560.dp, height = 180.dp))
}

private fun screenOf(colors: TerminalColors): TerminalScreen {
    val prompt = CellLook(foreground = colors.ansi[GREEN], isBold = true)
    val lines = listOf(
        lineOf(prompt to PROMPT, CellLook.Default to "tree src"),
        lineOf(CellLook.Default to "src"),
        lineOf(CellLook.Default to "├── main"),
        lineOf(CellLook.Default to "│   └── Terminal.kt"),
        lineOf(CellLook.Default to "└── test"),
        lineOf(prompt to PROMPT),
    )
    return TerminalScreen(
        columns = COLUMNS,
        lines = lines,
        cursors = listOf(ScreenCursor(column = PROMPT.length, row = lines.lastIndex)),
        badges = listOf(ScreenBadge(row = 0, kind = ScreenBadgeKind.Success)),
    )
}

private fun lineOf(vararg parts: Pair<CellLook, String>): ScreenLine {
    val starts = parts.runningFold(0) { column, [_, text] -> column + text.length }
    val runs = parts.zip(starts) { [look, text], column ->
        ScreenRun(column = column, columns = text.length, text = text, look = look)
    }
    return ScreenLine(runs)
}
