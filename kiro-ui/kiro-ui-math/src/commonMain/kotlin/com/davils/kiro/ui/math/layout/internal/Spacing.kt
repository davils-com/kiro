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

package com.davils.kiro.ui.math.layout.internal

import com.davils.kiro.ui.math.tex.internal.AtomKind

private const val EIGHTEENTH: Float = 1f / 18f
private const val OPTIONAL: Int = 4
private val Widths: List<Int> = listOf(0, 3, 4, 5)

private val Table: List<String> = listOf(
    "01670005",
    "11070005",
    "66006006",
    "77007007",
    "00000000",
    "01670005",
    "55055555",
    "51675055",
)

private val BeforeBinary: Set<AtomKind?> = setOf(
    null,
    AtomKind.Binary,
    AtomKind.Operator,
    AtomKind.Relation,
    AtomKind.Opening,
    AtomKind.Punctuation,
)

private val BehindBinary: Set<AtomKind?> = setOf(null, AtomKind.Relation, AtomKind.Closing, AtomKind.Punctuation)

internal object Spacing {
    fun between(left: AtomKind, right: AtomKind, style: MathStyle): Float {
        val code = Table[left.ordinal][right.ordinal].digitToInt()
        val isLeftOut = code >= OPTIONAL && style.isScript
        val width = Widths[code % OPTIONAL].takeUnless { isLeftOut } ?: 0
        return width * EIGHTEENTH * style.scale
    }

    fun settled(kinds: List<AtomKind?>): List<AtomKind?> {
        val settled = kinds.toMutableList()
        val atoms = kinds.indices.filter { index -> kinds[index] != null }
        atoms.forEachIndexed { place, index ->
            val before = atoms.getOrNull(place - 1)?.let(settled::get)
            val behind = atoms.getOrNull(place + 1)?.let(kinds::get)
            val isAlone = before in BeforeBinary || behind in BehindBinary
            if (settled[index] == AtomKind.Binary && isAlone) settled[index] = AtomKind.Ordinary
        }
        return settled
    }
}
