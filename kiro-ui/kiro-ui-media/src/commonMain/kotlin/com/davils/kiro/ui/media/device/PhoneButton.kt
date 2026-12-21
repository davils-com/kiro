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

package com.davils.kiro.ui.media.device

import androidx.compose.runtime.Immutable

/**
 * A side button of a phone frame, such as the power button of an [com.davils.kiro.ui.media.iphone.IPhone].
 *
 * @property edge the edge of the phone the button sits on.
 * @property offset the distance between the top of the phone and the button, as a fraction of the height of the phone.
 * @property length the length of the button, as a fraction of the height of the phone.
 * @since 1.0.0
 */
@Immutable
public class PhoneButton(
    public val edge: PhoneEdge,
    public val offset: Float,
    public val length: Float,
) {
    /**
     * Returns a copy of this [PhoneButton] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        edge: PhoneEdge = this.edge,
        offset: Float = this.offset,
        length: Float = this.length,
    ): PhoneButton = PhoneButton(
        edge = edge,
        offset = offset,
        length = length,
    )

    override fun equals(other: Any?): Boolean = other is PhoneButton && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PhoneButton(" +
        "edge=$edge, " +
        "offset=$offset, " +
        "length=$length)"

    private fun values(): List<Any?> = listOf(
        edge,
        offset,
        length,
    )
}
