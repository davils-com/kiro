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

private const val PERCENTS: Int = 10
private const val FIRST_VALUE: Int = 8
private const val VALUE_SIZE: Int = 4

internal object MathConstants {
    private val heads: List<String> = listOf(
        "ScriptPercentScaleDown",
        "ScriptScriptPercentScaleDown",
        "DelimitedSubFormulaMinHeight",
        "DisplayOperatorMinHeight",
    )

    private val names: List<String> = listOf(
        "MathLeading", "AxisHeight", "AccentBaseHeight", "FlattenedAccentBaseHeight", "SubscriptShiftDown",
        "SubscriptTopMax", "SubscriptBaselineDropMin", "SuperscriptShiftUp", "SuperscriptShiftUpCramped",
        "SuperscriptBottomMin", "SuperscriptBaselineDropMax", "SubSuperscriptGapMin",
        "SuperscriptBottomMaxWithSubscript", "SpaceAfterScript", "UpperLimitGapMin", "UpperLimitBaselineRiseMin",
        "LowerLimitGapMin", "LowerLimitBaselineDropMin", "StackTopShiftUp", "StackTopDisplayStyleShiftUp",
        "StackBottomShiftDown", "StackBottomDisplayStyleShiftDown", "StackGapMin", "StackDisplayStyleGapMin",
        "StretchStackTopShiftUp", "StretchStackBottomShiftDown", "StretchStackGapAboveMin", "StretchStackGapBelowMin",
        "FractionNumeratorShiftUp", "FractionNumeratorDisplayStyleShiftUp", "FractionDenominatorShiftDown",
        "FractionDenominatorDisplayStyleShiftDown", "FractionNumeratorGapMin", "FractionNumDisplayStyleGapMin",
        "FractionRuleThickness", "FractionDenominatorGapMin", "FractionDenomDisplayStyleGapMin",
        "SkewedFractionHorizontalGap", "SkewedFractionVerticalGap", "OverbarVerticalGap", "OverbarRuleThickness",
        "OverbarExtraAscender", "UnderbarVerticalGap", "UnderbarRuleThickness", "UnderbarExtraDescender",
        "RadicalVerticalGap", "RadicalDisplayStyleVerticalGap", "RadicalRuleThickness", "RadicalExtraAscender",
        "RadicalKernBeforeDegree", "RadicalKernAfterDegree",
    )

    fun read(table: FontBytes): Map<String, Int> = buildMap {
        heads.forEachIndexed { index, name ->
            val value = table.unsigned(index * 2)
            put(key = name, value = (value * PERCENTS).takeIf { index < 2 } ?: value)
        }
        names.forEachIndexed { index, name -> put(key = name, value = table.short(FIRST_VALUE + index * VALUE_SIZE)) }
        val raise = table.short(FIRST_VALUE + names.size * VALUE_SIZE)
        put(key = "RadicalDegreeBottomRaisePercent", value = raise * PERCENTS)
    }
}
