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

package com.davils.kiro.ui.transfer.picker

import androidx.compose.runtime.Immutable

private const val SEPARATORS: String = "/\\"

/**
 * What the dialog of [FilePicker.save] shows.
 *
 * Immutable. Two requests are equal when their values are.
 *
 * @property name the name the dialog suggests for the file, with its ending. The person can change it, except in a
 * browser that saves without a dialog.
 * @property title the title of the dialog, or `null` for the one of the system. A browser shows none.
 * @param extensions the endings of the files to offer, with or without their dot and in any case, or none for every
 * file.
 * @throws IllegalArgumentException if the name is blank, longer than [MAX_NAME_LENGTH], `.` or `..`, or holds a
 * separator or a control character, and if an extension is empty or holds anything but letters, digits, `+`, `-`, `_`
 * and inner dots.
 * @since 1.0.0
 */
@Immutable
public class SaveRequest(
    public val name: String,
    public val title: String? = null,
    extensions: Set<String> = emptySet(),
) {
    /**
     * The endings of the files to offer in lower case and without their dot.
     *
     * @since 1.0.0
     */
    public val extensions: Set<String> = endingsOf(extensions)

    init {
        val isPlain = name.none { char -> char in SEPARATORS || char.isISOControl() }
        val isFile = name.isNotBlank() && name !in setOf(".", "..")
        require(isPlain && isFile && name.length <= MAX_NAME_LENGTH) { "The name is not that of a file." }
    }

    override fun equals(other: Any?): Boolean = other is SaveRequest && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SaveRequest(hasTitle=${title != null}, extensions=$extensions)"

    private fun values(): List<Any?> = listOf(name, title, extensions)

    /**
     * What holds for every request.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * How many characters a name can have at most, which every file system takes.
         *
         * @since 1.0.0
         */
        public const val MAX_NAME_LENGTH: Int = 120
    }
}
