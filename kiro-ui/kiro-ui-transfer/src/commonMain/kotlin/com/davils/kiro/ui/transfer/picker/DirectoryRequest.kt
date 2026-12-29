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

/**
 * What the dialog of [FilePicker.pickDirectory] shows.
 *
 * Immutable. Two requests are equal when their values are.
 *
 * @property title the title of the dialog, or `null` for the one of the system.
 * @property start the absolute path of the directory the dialog opens in, or `null` for the one the system chooses. A
 * system that does not find it opens where it likes.
 * @throws IllegalArgumentException if the title or the path holds a null character.
 * @since 1.0.0
 */
@Immutable
public class DirectoryRequest(public val title: String? = null, public val start: String? = null) {
    init {
        val isWritable = listOfNotNull(title, start).none { text -> '\u0000' in text }
        require(isWritable) { "The title and the path hold no null character." }
    }

    override fun equals(other: Any?): Boolean =
        other is DirectoryRequest && title == other.title && start == other.start

    override fun hashCode(): Int = listOf(title, start).hashCode()

    override fun toString(): String = "DirectoryRequest(hasTitle=${title != null}, hasStart=${start != null})"
}
