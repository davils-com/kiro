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

package com.davils.kiro.ui.effects.ticker

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.DpSize
import kotlin.math.floor

@Composable
internal fun RollingText(text: String, look: TextStyle, roll: AnimationSpec<Float>, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    val figures = remember(text, look, measurer) { rollingFiguresOf(text = text, style = look, measurer = measurer) }
    val reel = remember { RollingReel() }
    val slots = figures.slots
    remember(slots) { reel.fit(slots) }
    LaunchedEffect(key1 = slots, key2 = roll) { reel.rollTo(digits = slots, spec = roll) }
    val measured = figures.layout.size
    val size = with(LocalDensity.current) { DpSize(width = measured.width.toDp(), height = measured.height.toDp()) }
    Canvas(modifier = modifier.size(size)) { drawFigures(figures = figures, reel = reel) }
}

private fun DrawScope.drawFigures(figures: RollingFigures, reel: RollingReel) {
    val last = figures.digits.lastIndex
    for (index in 0..last) {
        val left = figures.lefts[index]
        clipRect(left = left, top = 0f, right = figures.rights[index], bottom = size.height) {
            val isDigit = figures.digits[index] != NO_DIGIT
            if (!isDigit) drawText(textLayoutResult = figures.layout)
            if (isDigit) drawDigit(figures = figures, value = reel.valueOf(slot = last - index), left = left)
        }
    }
}

private fun DrawScope.drawDigit(figures: RollingFigures, value: Float, left: Float) {
    val whole = floor(value)
    val part = value - whole
    val digit = whole.toInt().mod(DIGITS)
    drawText(textLayoutResult = figures.glyphs[digit], topLeft = Offset(x = left, y = -part * size.height))
    if (part <= 0f) return
    val next = (digit + 1).mod(DIGITS)
    drawText(textLayoutResult = figures.glyphs[next], topLeft = Offset(x = left, y = (1f - part) * size.height))
}
