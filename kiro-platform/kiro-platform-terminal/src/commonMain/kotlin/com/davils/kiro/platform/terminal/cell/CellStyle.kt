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

package com.davils.kiro.platform.terminal.cell

import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import kotlin.jvm.JvmInline

/**
 * How a cell is written, without its colors.
 *
 * @property bits the packed style, the same for cells of one style.
 * @since 1.0.0
 */
@JvmInline
public value class CellStyle internal constructor(internal val bits: Int) {
    /**
     * Whether the text is bold.
     *
     * @since 1.0.0
     */
    public val isBold: Boolean get() = bits and StyleBits.BOLD != 0

    /**
     * Whether the text is faint.
     *
     * @since 1.0.0
     */
    public val isFaint: Boolean get() = bits and StyleBits.FAINT != 0

    /**
     * Whether the text is italic.
     *
     * @since 1.0.0
     */
    public val isItalic: Boolean get() = bits and StyleBits.ITALIC != 0

    /**
     * Whether the text blinks.
     *
     * @since 1.0.0
     */
    public val isBlinking: Boolean get() = bits and StyleBits.BLINK != 0

    /**
     * Whether the two colors change places.
     *
     * @since 1.0.0
     */
    public val isInverse: Boolean get() = bits and StyleBits.INVERSE != 0

    /**
     * Whether the text is there but not shown.
     *
     * @since 1.0.0
     */
    public val isHidden: Boolean get() = bits and StyleBits.HIDDEN != 0

    /**
     * Whether the text is struck through.
     *
     * @since 1.0.0
     */
    public val isStruck: Boolean get() = bits and StyleBits.STRUCK != 0

    /**
     * Whether a line runs above the text.
     *
     * @since 1.0.0
     */
    public val isOverlined: Boolean get() = bits and StyleBits.OVERLINED != 0

    /**
     * How the text is underlined.
     *
     * @since 1.0.0
     */
    public val underline: UnderlineKind get() = UnderlineKind.entries[StyleBits.underlineOf(bits)]

    /**
     * Whether the character takes this cell and the next one.
     *
     * @since 1.0.0
     */
    public val isWide: Boolean get() = bits and StyleBits.WIDE != 0

    /**
     * Whether the cell is the second half of the character before it.
     *
     * @since 1.0.0
     */
    public val isSecondHalf: Boolean get() = bits and StyleBits.SECOND_HALF != 0

    /**
     * Whether the cell belongs to a text of another size, which is in the texts of its frame and not to be drawn as
     * usual.
     *
     * @since 1.0.0
     */
    public val isScaled: Boolean get() = bits and StyleBits.SCALED != 0

    internal val isSilent: Boolean get() = bits and (StyleBits.SECOND_HALF or StyleBits.FILLER) != 0
}
