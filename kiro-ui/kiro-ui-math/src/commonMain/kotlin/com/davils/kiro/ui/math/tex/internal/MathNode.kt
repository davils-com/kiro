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

package com.davils.kiro.ui.math.tex.internal

internal sealed interface MathNode {
    sealed interface Sign : MathNode

    sealed interface Decorated : MathNode {
        val base: MathNode
    }

    class Row(val children: List<MathNode>) : MathNode

    class Symbol(val code: Int, val kind: AtomKind) : Sign

    class Sum(val code: Int, val hasLimits: Boolean) : Sign

    class Function(val name: String, val hasLimits: Boolean) : Sign

    class Words(val text: String, val isBold: Boolean, val isItalic: Boolean) : Sign

    class Fraction(
        val numerator: MathNode,
        val denominator: MathNode,
        val hasRule: Boolean = true,
        val level: MathLevel? = null,
    ) : MathNode

    class Root(val body: MathNode, val degree: MathNode?) : MathNode

    class Scripts(val base: MathNode, val above: MathNode?, val below: MathNode?) : MathNode

    class Stack(val base: MathNode, val above: MathNode?, val below: MathNode?, val kind: AtomKind) : MathNode

    class Fence(val opening: Int?, val parts: List<MathNode>, val middles: List<Int>, val closing: Int?) : MathNode

    class Delimiter(val code: Int?, val size: Float, val kind: AtomKind) : Sign

    class Accent(override val base: MathNode, val code: Int, val isWide: Boolean) : Decorated

    class Line(override val base: MathNode, val isAbove: Boolean) : Decorated

    class Brace(override val base: MathNode, val isAbove: Boolean) : Decorated

    class Negated(override val base: MathNode) : Decorated

    class Frame(override val base: MathNode) : Decorated

    class Hidden(override val base: MathNode) : Decorated

    class Space(val width: Float) : Sign

    class Leveled(override val base: MathNode, val level: MathLevel) : Decorated

    class Grid(val rows: List<List<MathNode>>, val look: GridLook) : MathNode
}
