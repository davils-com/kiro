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

package com.davils.kiro.ui.components.tagsinput

import androidx.compose.runtime.Immutable

/**
 * Which tags a [TagsInput] takes and how they are entered.
 *
 * @property max the highest number of tags; what is entered beyond it is refused.
 * @property delimiter the character that ends a tag while typing and splits a pasted text into tags, next to a line
 * break.
 * @property isClearable whether a button at the end of the field removes every tag at once.
 * @property validate decides for a trimmed text whether it is taken as a tag; a tag that is there already is always
 * refused.
 * @since 1.0.0
 */
@Immutable
public class TagsInputOptions(
    public val max: Int = Int.MAX_VALUE,
    public val delimiter: Char = ',',
    public val isClearable: Boolean = false,
    public val validate: (tag: String) -> Boolean = { true },
) {
    /**
     * Returns a copy of this [TagsInputOptions] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        max: Int = this.max,
        delimiter: Char = this.delimiter,
        isClearable: Boolean = this.isClearable,
        validate: (tag: String) -> Boolean = this.validate,
    ): TagsInputOptions = TagsInputOptions(
        max = max,
        delimiter = delimiter,
        isClearable = isClearable,
        validate = validate,
    )

    override fun equals(other: Any?): Boolean = other is TagsInputOptions && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "TagsInputOptions(" +
        "max=$max, " +
        "delimiter=$delimiter, " +
        "isClearable=$isClearable, " +
        "validate=$validate)"

    private fun values(): List<Any?> = listOf(
        max,
        delimiter,
        isClearable,
        validate,
    )
}
