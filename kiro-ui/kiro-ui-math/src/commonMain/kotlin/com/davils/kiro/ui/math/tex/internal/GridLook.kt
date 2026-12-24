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

internal class GridLook(
    val sides: List<ColumnSide>,
    val gaps: List<Float>,
    val level: MathLevel,
    val leading: Float,
    val opening: Int? = null,
    val closing: Int? = null,
    val isPaired: Boolean = false,
) {
    fun sideOf(column: Int): ColumnSide = sides[column % sides.size]

    fun gapAfter(column: Int): Float = gaps[column % gaps.size]
}
