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

package com.davils.kiro.application.addon.navigation.outlet.internal

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import com.davils.kiro.application.addon.navigation.outlet.OutletStyle
import com.davils.kiro.application.addon.navigation.route.SheetSide
import com.davils.kiro.ui.components.primitive.overlay.Side
import kotlin.math.roundToInt

internal fun transitionOf(
    operation: StackOperation,
    style: OutletStyle,
    isReduced: Boolean,
    isReversed: Boolean,
): ContentTransform {
    val still = EnterTransition.None togetherWith ExitTransition.None
    if (isReduced) return still
    return when (operation) {
        StackOperation.None -> {
            still
        }

        StackOperation.Push -> {
            slideOf(style = style, sign = signOf(isForward = true, isReversed = isReversed))
        }

        StackOperation.Pop -> {
            slideOf(style = style, sign = signOf(isForward = false, isReversed = isReversed))
        }

        StackOperation.Replace -> {
            fadeIn(specOf(style), style.initialAlpha) togetherWith fadeOut(specOf(style))
        }

        StackOperation.Reset -> {
            val enter = fadeIn(specOf(style), style.initialAlpha) + scaleIn(specOf(style), style.initialScale)
            enter togetherWith fadeOut(specOf(style), style.initialAlpha)
        }
    }
}

internal fun sideOf(side: SheetSide): Side = when (side) {
    SheetSide.Start -> Side.Start
    SheetSide.End -> Side.End
    SheetSide.Top -> Side.Top
    SheetSide.Bottom -> Side.Bottom
}

private fun slideOf(style: OutletStyle, sign: Int): ContentTransform {
    val distance = { width: Int -> (width * style.slideFraction * sign).roundToInt() }
    val enter = slideInHorizontally(specOf(style), distance) + fadeIn(specOf(style), style.initialAlpha)
    val exit = slideOutHorizontally(specOf(style)) { width -> -distance(width) } +
        fadeOut(specOf(style), style.initialAlpha)
    return enter togetherWith exit
}

private fun signOf(isForward: Boolean, isReversed: Boolean): Int {
    val isPositive = isForward != isReversed
    return 1.takeIf { isPositive } ?: -1
}

private fun <T> specOf(style: OutletStyle): FiniteAnimationSpec<T> =
    tween(durationMillis = style.duration.inWholeMilliseconds.toInt(), easing = style.easing)
