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

package com.davils.kiro.ui.core.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colors of text and icons, from the strongest to the faintest.
 *
 * @property strong the color of headings, of labels and of every text that has to stand out.
 * @property default the color of running text.
 * @property subtle the color of subdued text such as descriptions and hints.
 * @property faint the color of what only has to be seen, not read, such as a disabled mark or a watermark.
 * @since 1.0.0
 */
@Immutable
public class ContentColors(
    public val strong: Color,
    public val default: Color,
    public val subtle: Color,
    public val faint: Color,
) {
    /**
     * Returns a copy of this [ContentColors] with the given values replaced and every other value kept.
     *
     * @param strong the new value of [strong].
     * @param default the new value of [default].
     * @param subtle the new value of [subtle].
     * @param faint the new value of [faint].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        strong: Color = this.strong,
        default: Color = this.default,
        subtle: Color = this.subtle,
        faint: Color = this.faint,
    ): ContentColors = ContentColors(
        strong = strong,
        default = default,
        subtle = subtle,
        faint = faint,
    )

    override fun equals(other: Any?): Boolean = other is ContentColors && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "ContentColors(" +
        "strong=$strong, " +
        "default=$default, " +
        "subtle=$subtle, " +
        "faint=$faint)"

    private fun values(): List<Any?> = listOf(
        strong,
        default,
        subtle,
        faint,
    )
}
