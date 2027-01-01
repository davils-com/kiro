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

package com.davils.kiro.platform.terminal.frame

import com.davils.kiro.platform.terminal.picture.PictureCut
import com.davils.kiro.platform.terminal.picture.PictureLayer
import com.davils.kiro.platform.terminal.picture.TerminalPicture

/**
 * A picture, or a part of one, in a [TerminalFrame].
 *
 * The [cut] of the picture is stretched over the whole [area]. Only what lies in the [rows] and [columns] is to be
 * drawn: the rest has left the screen or was written over.
 *
 * @property picture the picture.
 * @property cut the part of it that is shown.
 * @property area where the part lies.
 * @property rows the lines that show it.
 * @property columns the columns that show it.
 * @property layer where it lies between the cells.
 * @since 1.0.0
 */
public class ShownPicture internal constructor(
    public val picture: TerminalPicture,
    public val cut: PictureCut,
    public val area: CellArea,
    public val rows: IntRange,
    public val columns: IntRange,
    public val layer: PictureLayer,
) {
    /**
     * Compares the picture and where it is.
     *
     * @param other what to compare with.
     * @return whether both are the same.
     * @since 1.0.0
     */
    override fun equals(other: Any?): Boolean = other is ShownPicture && values() == other.values()

    /**
     * Returns the hash of the picture and where it is.
     *
     * @return the hash.
     * @since 1.0.0
     */
    override fun hashCode(): Int = values().hashCode()

    /**
     * Shows the picture and where it is.
     *
     * @return the shown picture as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ShownPicture($picture, rows=$rows, columns=$columns, layer=$layer)"

    private fun values(): List<Any> = listOf(picture.number, cut, area, rows, columns, layer)
}
