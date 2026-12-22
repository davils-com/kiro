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

private const val JOINTS: String = "+-_."

/**
 * What a [FilePicker] lets a person pick.
 *
 * Immutable. Two requests are equal when their values are.
 *
 * @property title the title of the dialog, or `null` for the one of the system. A browser shows none.
 * @property isMultiple whether the person may pick more than one file.
 * @param extensions the endings of the files to offer, with or without their dot and in any case, or none for every
 * file.
 * @throws IllegalArgumentException if an extension is empty or holds anything but letters, digits, `+`, `-`, `_` and
 * inner dots.
 * @since 1.0.0
 */
@Immutable
public class FileRequest(
    public val title: String? = null,
    public val isMultiple: Boolean = false,
    extensions: Set<String> = emptySet(),
) {
    /**
     * The endings of the files to offer in lower case and without their dot. They only help the person: check what was
     * picked, since most dialogs let them pick another file.
     *
     * @since 1.0.0
     */
    public val extensions: Set<String> = extensions.mapTo(mutableSetOf(), ::endingOf)

    override fun equals(other: Any?): Boolean = other is FileRequest && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "FileRequest(isMultiple=$isMultiple, extensions=$extensions)"

    private fun values(): List<Any?> = listOf(title, isMultiple, extensions)

    private fun endingOf(extension: String): String {
        val ending = extension.lowercase().removePrefix(".")
        val isPlain = ending.all { char -> char.isLetterOrDigit() || char in JOINTS }
        require(ending.isNotEmpty() && !ending.startsWith(prefix = ".") && isPlain) {
            "An extension holds letters, digits, '+', '-', '_' and inner dots only."
        }
        return ending
    }
}
