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

internal class ScriptShifts(val up: Float, val down: Float) {
    companion object {
        fun of(base: MathBox, above: MathBox?, below: MathBox?, style: MathStyle): ScriptShifts {
            val up = above?.let { box -> upOf(base = base, box = box, style = style) } ?: 0f
            val down = below?.let { box -> downOf(base = base, box = box, style = style) } ?: 0f
            if (above == null || below == null) return ScriptShifts(up = up, down = down)
            val gap = up - above.depth - (below.height - down)
            val missing = (style.of(MathConstant.SubSuperscriptGapMin) - gap).coerceAtLeast(0f)
            val bottom = style.of(MathConstant.SuperscriptBottomMaxWithSubscript) - (up - above.depth)
            val raised = bottom.coerceIn(minimumValue = 0f, maximumValue = missing)
            return ScriptShifts(up = up + raised, down = down + missing - raised)
        }

        private fun upOf(base: MathBox, box: MathBox, style: MathStyle): Float {
            val drop = base.height - style.of(MathConstant.SuperscriptBaselineDropMax)
            val cramped = MathConstant.SuperscriptShiftUpCramped.takeIf { style.isCramped }
            val shift = cramped ?: MathConstant.SuperscriptShiftUp
            val bottom = box.depth + style.of(MathConstant.SuperscriptBottomMin)
            return maxOf(a = drop.takeUnless { base.isSingle } ?: 0f, b = style.of(shift), c = bottom)
        }

        private fun downOf(base: MathBox, box: MathBox, style: MathStyle): Float {
            val drop = base.depth + style.of(MathConstant.SubscriptBaselineDropMin)
            val top = box.height - style.of(MathConstant.SubscriptTopMax)
            return maxOf(
                a = drop.takeUnless { base.isSingle } ?: 0f,
                b = style.of(MathConstant.SubscriptShiftDown),
                c = top,
            )
        }
    }
}
