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

package com.davils.kiro.ui.motion.art.swarm

import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Density
import com.davils.kiro.ui.motion.glyphsOf

private const val MAX_SYMBOLS: Int = 256

internal class SwarmSymbols(private val measurer: TextMeasurer?, private val style: SwarmArtStyle) {
    private val atlases = HashMap<String, Entry>()
    private var density = Density(density = 1f)

    fun atlasOf(symbols: String?, density: Density): SymbolAtlas? {
        val text = symbols ?: style.symbols
        val current = Density(density = density.density, fontScale = density.fontScale)
        if (current != this.density) atlases.clear()
        this.density = current
        return atlases.getOrPut(text) { entryOf(text) }.atlas
    }

    private fun entryOf(text: String): Entry {
        val glyphs = glyphsOf(text).take(MAX_SYMBOLS)
        if (measurer == null || glyphs.isEmpty()) return Entry(atlas = null)
        val layouts = glyphs.map { symbol ->
            measurer.measure(text = symbol, style = style.textStyle, density = density)
        }
        return Entry(SymbolAtlas(layouts = layouts, density = density))
    }

    private class Entry(val atlas: SymbolAtlas?)
}
