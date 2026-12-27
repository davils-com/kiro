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

package com.davils.kiro.ui.core.accessibility

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import kotlin.math.ceil

/**
 * Returns this size grown as much as the texts around it are, for what belongs to a text and would be too small or too
 * narrow next to a large one, such as the height of a button or the box of a checkbox.
 *
 * A text that is smaller than normal leaves the size as it is, so that a control stays large enough to be hit.
 *
 * @return the size times the scale of the texts, at least this size.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun Dp.scaledWithText(): Dp = this * LocalDensity.current.fontScale.coerceAtLeast(1f)

/**
 * Returns this number of lines grown as much as the texts are, so that a text that is cut after it says as much when a
 * person reads it larger.
 *
 * @return the number of lines times the scale of the texts, rounded up, at least this number.
 * @since 1.0.0
 */
@Composable
@ReadOnlyComposable
public fun Int.linesScaledWithText(): Int = ceil(this * LocalDensity.current.fontScale.coerceAtLeast(1f)).toInt()

/**
 * Enlarges everything in [content] by the scale of the texts, for what is drawn as one picture and would fall apart if
 * only its texts grew, such as the controls of a player or a splash screen.
 *
 * @param maximum the scale the content is enlarged by at most; one below `1` counts as `1`.
 * @param content the content, in which texts are no longer scaled on their own.
 * @since 1.0.0
 */
@Composable
public fun ZoomedWithText(maximum: Float = Float.MAX_VALUE, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val zoom = density.fontScale.coerceIn(minimumValue = 1f, maximumValue = maxOf(a = maximum, b = 1f))
    val zoomed = Density(density = density.density * zoom, fontScale = minOf(a = density.fontScale, b = 1f))
    CompositionLocalProvider(LocalDensity provides zoomed, content = content)
}
