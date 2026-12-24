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

package com.davils.kiro.gradle.glyph.font

internal enum class GlyphOperator(val code: Int) {
    HorizontalStem(1),
    VerticalStem(3),
    VerticalMove(4),
    Line(5),
    HorizontalLine(6),
    VerticalLine(7),
    Curve(8),
    LocalCall(10),
    Return(11),
    End(14),
    MaskedHorizontalStem(18),
    HintMask(19),
    CounterMask(20),
    Move(21),
    HorizontalMove(22),
    MaskedVerticalStem(23),
    CurvesThenLine(24),
    LinesThenCurve(25),
    VerticalCurves(26),
    HorizontalCurves(27),
    GlobalCall(29),
    VerticalStart(30),
    HorizontalStart(31),
    HorizontalFlex(134),
    Flex(135),
    ShortFlex(136),
    CornerFlex(137),
    ;

    companion object {
        fun of(code: Int): GlyphOperator =
            requireNotNull(entries.firstOrNull { entry -> entry.code == code }) { "The font uses the operator $code" }
    }
}
