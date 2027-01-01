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

package com.davils.kiro.platform.terminal.picture

/**
 * A picture a program sent. It never changes, so whoever draws it can keep what it made of the [bytes] under the
 * [number].
 *
 * @property number the number of the picture, never used twice in one terminal.
 * @property format how the [bytes] are to be read.
 * @property width how many pixels it is wide.
 * @property height how many pixels it is high.
 * @property bytes the content, which must not be changed.
 * @since 1.0.0
 */
public class TerminalPicture internal constructor(
    public val number: Long,
    public val format: PictureFormat,
    public val width: Int,
    public val height: Int,
    public val bytes: ByteArray,
) {
    /**
     * Shows the number and the size, never the content.
     *
     * @return the picture as text.
     * @since 1.0.0
     */
    override fun toString(): String = "TerminalPicture($number, $format, ${width}x$height)"
}
