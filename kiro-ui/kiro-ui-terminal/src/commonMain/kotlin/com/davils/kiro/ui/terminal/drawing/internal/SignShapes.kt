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

package com.davils.kiro.ui.terminal.drawing.internal

internal object SignShapes {
    private val drawn: List<IntRange> = listOf(0x2500..0x259F, 0x2800..0x28FF, 0x1FB00..0x1FB3B, 0xE0B0..0xE0BF)

    private val sources: List<(code: Int, box: SignBox) -> SignShape?> = listOf(
        CrossShapes::of,
        LineShapes::of,
        BlockShapes::of,
        DotShapes::of,
        ArrowShapes::of,
    )

    fun isDrawn(code: Int): Boolean = drawn.any { codes -> code in codes }

    fun of(code: Int, box: SignBox): SignShape? = sources.firstNotNullOfOrNull { source -> source(code, box) }
}
