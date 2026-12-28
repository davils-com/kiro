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

package com.davils.kiro.ui.data.filetree

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * How a [FileTree] shows a [FileStatus]: a letter behind the name of a file, said as a word.
 *
 * @property letter the letter shown behind the name.
 * @property label the word a screen reader says for the status.
 * @property color the color of the letter.
 * @since 1.0.0
 */
@Immutable
public class FileStatusMark(
    public val letter: String,
    public val label: String,
    public val color: Color,
) {
    /**
     * Returns a copy of this [FileStatusMark] with the given values replaced and every other value kept.
     *
     * @param letter the new value of [letter].
     * @param label the new value of [label].
     * @param color the new value of [color].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        letter: String = this.letter,
        label: String = this.label,
        color: Color = this.color,
    ): FileStatusMark = FileStatusMark(letter = letter, label = label, color = color)

    override fun equals(other: Any?): Boolean = other is FileStatusMark && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FileStatusMark(letter=$letter, label=$label, color=$color)"

    private fun values(): List<Any> = listOf(letter, label, color)
}
