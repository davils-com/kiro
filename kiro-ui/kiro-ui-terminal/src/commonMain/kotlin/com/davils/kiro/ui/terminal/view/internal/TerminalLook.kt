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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import com.davils.kiro.ui.terminal.drawing.internal.CellMetrics
import com.davils.kiro.ui.terminal.drawing.internal.GlyphBook
import com.davils.kiro.ui.terminal.drawing.internal.ScreenPainter
import com.davils.kiro.ui.terminal.resources.Res
import com.davils.kiro.ui.terminal.resources.symbols_nerd_font_mono
import com.davils.kiro.ui.terminal.view.TerminalViewStyle
import org.jetbrains.compose.resources.Font

private const val NO_LIGATURES: String = """"liga" 0, "clig" 0, "calt" 0"""

@Composable
internal fun rememberPainter(style: TerminalViewStyle): ScreenPainter {
    val symbol = Font(Res.font.symbols_nerd_font_mono)
    val measurer = rememberTextMeasurer(cacheSize = 0)
    return remember(style, symbol, measurer) {
        val features = NO_LIGATURES.takeIf { !style.hasLigatures } ?: style.text.fontFeatureSettings
        val text = style.text.copy(fontFeatureSettings = features)
        ScreenPainter(
            metrics = CellMetrics.of(measurer = measurer, style = text, lineHeight = style.lineHeight),
            book = GlyphBook(measurer = measurer, style = text, symbols = FontFamily(symbol)),
            style = style,
        )
    }
}
