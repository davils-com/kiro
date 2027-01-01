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

package com.davils.kiro.ui.terminal.view.internal

import androidx.compose.foundation.v2.ScrollbarAdapter
import com.davils.kiro.ui.terminal.input.TerminalInput
import com.davils.kiro.ui.terminal.view.TerminalViewState
import kotlin.math.roundToLong

internal class HistoryAdapter(
    private val state: TerminalViewState,
    private val input: TerminalInput,
    private val lineHeight: Int,
) : ScrollbarAdapter {
    override val scrollOffset: Double get() = (state.screen.top - state.screen.first).toDouble() * lineHeight

    override val contentSize: Double
        get() = (state.screen.bottom - state.screen.first + state.screen.lines.size).toDouble() * lineHeight

    override val viewportSize: Double
        get() {
            val lines = state.screen.lines
            return lines.size.toDouble() * lineHeight
        }

    override suspend fun scrollTo(scrollOffset: Double) {
        val screen = state.screen
        val line = screen.first + (scrollOffset / lineHeight).roundToLong()
        val last = maxOf(a = screen.first, b = screen.bottom)
        input.scrollTo(line.coerceIn(minimumValue = screen.first, maximumValue = last))
    }
}
