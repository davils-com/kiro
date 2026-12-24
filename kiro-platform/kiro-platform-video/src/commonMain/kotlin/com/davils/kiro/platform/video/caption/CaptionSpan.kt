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

package com.davils.kiro.platform.video.caption

/**
 * A piece of a caption that looks the same.
 *
 * @property text the text, which may hold line breaks.
 * @property isBold whether it is bold.
 * @property isItalic whether it is italic.
 * @property isUnderlined whether it is underlined.
 * @property voice who says it, or `null` when the caption does not tell.
 * @since 1.0.0
 */
public class CaptionSpan(
    public val text: String,
    public val isBold: Boolean = false,
    public val isItalic: Boolean = false,
    public val isUnderlined: Boolean = false,
    public val voice: String? = null,
) {
    /**
     * Returns a copy of this [CaptionSpan] with the given values replaced and every other value kept.
     *
     * @param text the new value of [text].
     * @param isBold the new value of [isBold].
     * @param isItalic the new value of [isItalic].
     * @param isUnderlined the new value of [isUnderlined].
     * @param voice the new value of [voice].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        text: String = this.text,
        isBold: Boolean = this.isBold,
        isItalic: Boolean = this.isItalic,
        isUnderlined: Boolean = this.isUnderlined,
        voice: String? = this.voice,
    ): CaptionSpan = CaptionSpan(
        text = text,
        isBold = isBold,
        isItalic = isItalic,
        isUnderlined = isUnderlined,
        voice = voice,
    )

    override fun equals(other: Any?): Boolean = other is CaptionSpan && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CaptionSpan(" +
        "text=$text, " +
        "isBold=$isBold, " +
        "isItalic=$isItalic, " +
        "isUnderlined=$isUnderlined, " +
        "voice=${voice ?: "nobody"})"

    private fun values(): List<Any?> = listOf(text, isBold, isItalic, isUnderlined, voice)
}
