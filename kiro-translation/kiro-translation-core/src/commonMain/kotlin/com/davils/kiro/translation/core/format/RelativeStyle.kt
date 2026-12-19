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

package com.davils.kiro.translation.core.format

/**
 * How a relative time is written.
 *
 * Immutable and thread-safe.
 *
 * @property numeric whether a near time is written in words, such as `gestern`.
 * @property width how much room it takes.
 * @since 1.0.0
 */
public class RelativeStyle(
    public val numeric: RelativeNumeric = RelativeNumeric.Auto,
    public val width: FormatWidth = FormatWidth.Long,
) {
    override fun equals(other: Any?): Boolean =
        other is RelativeStyle && numeric == other.numeric && width == other.width

    override fun hashCode(): Int = (numeric to width).hashCode()

    override fun toString(): String = "RelativeStyle(numeric=$numeric, width=$width)"
}
