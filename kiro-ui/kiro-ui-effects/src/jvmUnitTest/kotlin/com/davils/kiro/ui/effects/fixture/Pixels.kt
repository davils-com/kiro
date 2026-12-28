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

package com.davils.kiro.ui.effects.fixture

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage

@OptIn(ExperimentalTestApi::class)
internal fun SemanticsNodeInteraction.colorAt(x: Int, y: Int): Color {
    val image = captureToImage()
    val pixels = image.toPixelMap()
    return pixels[x, y]
}

@OptIn(ExperimentalTestApi::class)
internal fun SemanticsNodeInteraction.countOf(color: Color): Int {
    val image = captureToImage()
    val pixels = image.toPixelMap()
    return (0 until pixels.width).sumOf { x -> (0 until pixels.height).count { y -> pixels[x, y] == color } }
}

@OptIn(ExperimentalTestApi::class)
internal fun SemanticsNodeInteraction.leftOf(color: Color): Int {
    val image = captureToImage()
    val pixels = image.toPixelMap()
    return (0 until pixels.width).first { x -> (0 until pixels.height).any { y -> pixels[x, y] == color } }
}
