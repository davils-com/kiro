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

/**
 * The value of a [SignaturePad]: the strokes drawn on it or the name typed instead. Drawing removes a typed name and
 * typing removes the strokes, so at most one of them is set.
 *
 * @property strokes the strokes in the order they were drawn.
 * @property typedName the name typed instead of drawing, or an empty text.
 * @since 1.0.0
 */
@Immutable
public class Signature(
    public val strokes: List<SignatureStroke> = emptyList(),
    public val typedName: String = "",
) {
    /**
     * Whether nothing was drawn and no name was typed.
     *
     * @since 1.0.0
     */
    public val isEmpty: Boolean
        get() = strokes.isEmpty() && typedName.isBlank()

    /**
     * Returns a copy of this [Signature] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(strokes: List<SignatureStroke> = this.strokes, typedName: String = this.typedName): Signature =
        Signature(strokes = strokes, typedName = typedName)

    override fun equals(other: Any?): Boolean = other is Signature && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "Signature(" +
        "strokes=$strokes, " +
        "typedName=$typedName)"

    private fun values(): List<Any?> = listOf(
        strokes,
        typedName,
    )
}
