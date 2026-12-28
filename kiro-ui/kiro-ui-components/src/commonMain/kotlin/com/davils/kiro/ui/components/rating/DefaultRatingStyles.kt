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

package com.davils.kiro.ui.components.rating

import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.disabledAlpha
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Star

private const val DEFAULT_STEPS: Float = 5f
private const val SMALL_STEPS: Float = 4f
private const val LARGE_STEPS: Float = 6f
private const val GAP_STEPS: Float = 0.5f

private val stepsBySize: Map<RatingSize, Float> = mapOf(
    RatingSize.Default to DEFAULT_STEPS,
    RatingSize.Sm to SMALL_STEPS,
    RatingSize.Lg to LARGE_STEPS,
)

internal fun defaultRatingStyle(theme: Theme, size: RatingSize): RatingStyle {
    val steps = requireNotNull(stepsBySize[size]) { "No default style for the rating size $size." }
    val star = Lucide.Star
    return RatingStyle(
        icon = star,
        filledIcon = star.copy(paths = star.paths.map { path -> path.copy(isFilled = true) }),
        size = theme.spacing(steps),
        gap = theme.spacing(GAP_STEPS),
        emptyColor = theme.colors.stroke.strong,
        filledColor = theme.colors.rating.fill,
        filledOutlineColor = theme.colors.rating.outline,
        focusShape = theme.radii.shape(theme.radii.sm),
        disabledAlpha = theme.disabledAlpha,
        label = RatingText(theme.formats)::of,
    )
}
