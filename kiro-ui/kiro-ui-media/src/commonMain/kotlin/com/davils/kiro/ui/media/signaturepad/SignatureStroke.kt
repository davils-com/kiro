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

package com.davils.kiro.ui.media.signaturepad

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset

/**
 * One stroke of a [Signature]: the points a pointer passed while it was down, in the order it passed them.
 *
 * @property points the points of the stroke, as fractions of the width and the height of the pad, so that a signature
 * keeps its shape at every size.
 * @since 1.0.0
 */
@Immutable
public class SignatureStroke(
    public val points: List<Offset>,
) {
    /**
     * Returns a copy of this [SignatureStroke] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(points: List<Offset> = this.points): SignatureStroke = SignatureStroke(points = points)

    override fun equals(other: Any?): Boolean = other is SignatureStroke && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SignatureStroke(" +
        "points=$points)"

    private fun values(): List<Any?> = listOf(
        points,
    )
}
