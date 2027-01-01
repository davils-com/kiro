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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntRect

/**
 * A picture on a [TerminalScreen].
 *
 * The [cut] of the image is stretched over the whole [area], and what lies in the [rows] and [columns] is drawn.
 *
 * @property image the image.
 * @property cut the part of it that is shown, in pixels.
 * @property area where the part lies.
 * @property rows the lines that show it.
 * @property columns the columns that show it.
 * @property layer where it lies between the cells.
 * @constructor Creates a picture.
 * @since 1.0.0
 */
@Immutable
public class ScreenPicture(
    public val image: ImageBitmap,
    public val cut: IntRect,
    public val area: ScreenArea,
    public val rows: IntRange,
    public val columns: IntRange,
    public val layer: ScreenPictureLayer = ScreenPictureLayer.AboveText,
) {
    override fun equals(other: Any?): Boolean = other is ScreenPicture && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ScreenPicture(cut=$cut, area=$area, rows=$rows, columns=$columns, layer=$layer)"

    private fun values(): List<Any> = listOf(image, cut, area, rows, columns, layer)
}
