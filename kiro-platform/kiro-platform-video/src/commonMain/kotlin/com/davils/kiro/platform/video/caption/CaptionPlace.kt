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
 * Where a caption is shown on the video.
 *
 * @property top how far down the caption begins, as a fraction of the height, or `null` for the usual place at the
 *   bottom.
 * @property start how far from the start side its anchor lies, as a fraction of the width, or `null` for the usual
 *   place of its alignment.
 * @property align how its lines are aligned.
 * @throws IllegalArgumentException if a fraction lies outside of 0 to 1.
 * @since 1.0.0
 */
public class CaptionPlace(
    public val top: Float? = null,
    public val start: Float? = null,
    public val align: CaptionAlign = CaptionAlign.Center,
) {
    init {
        val isInside = listOfNotNull(top, start).all { fraction -> fraction in 0f..1f }
        require(isInside) { "A caption lies on the video, not at ${top ?: USUAL} and ${start ?: USUAL}" }
    }

    /**
     * Returns a copy of this [CaptionPlace] with the given values replaced and every other value kept.
     *
     * @param top the new value of [top].
     * @param start the new value of [start].
     * @param align the new value of [align].
     * @return the copy.
     * @since 1.0.0
     */
    public fun copy(
        top: Float? = this.top,
        start: Float? = this.start,
        align: CaptionAlign = this.align,
    ): CaptionPlace = CaptionPlace(top = top, start = start, align = align)

    override fun equals(other: Any?): Boolean = other is CaptionPlace && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "CaptionPlace(top=${top ?: USUAL}, start=${start ?: USUAL}, align=$align)"

    private fun values(): List<Any?> = listOf(top, start, align)

    private companion object {
        const val USUAL: String = "usual"
    }
}
