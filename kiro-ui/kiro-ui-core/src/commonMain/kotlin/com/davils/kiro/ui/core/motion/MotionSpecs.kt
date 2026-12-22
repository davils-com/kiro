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

package com.davils.kiro.ui.core.motion

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.davils.kiro.ui.core.Theme
import com.davils.kore.core.annotation.DavilsInternal
import kotlin.time.Duration

/**
 * Animates with [easing] for [duration], or jumps to the end when this motion is reduced.
 *
 * @param T the type of the animated value.
 * @param duration how long the animation takes.
 * @param easing the curve of the animation.
 * @return the animation.
 * @since 1.0.0
 */
@DavilsInternal
public fun <T> Motion.tweenOf(duration: Duration, easing: Easing = easings.standard): FiniteAnimationSpec<T> {
    if (isReduced) return snap()
    return tween(durationMillis = millisOf(duration), easing = easing)
}

/**
 * Animates like the spring [token], or jumps to the end when this motion is reduced.
 *
 * @param T the type of the animated value.
 * @param token the spring.
 * @return the animation.
 * @since 1.0.0
 */
@DavilsInternal
public fun <T> Motion.springOf(token: MotionSpring): FiniteAnimationSpec<T> {
    if (isReduced) return snap()
    return spring(dampingRatio = token.dampingRatio, stiffness = token.stiffness)
}

/**
 * Animates with [easing] for [duration], or jumps to the end when the motion of this theme is reduced.
 *
 * @param T the type of the animated value.
 * @param duration how long the animation takes.
 * @param easing the curve of the animation.
 * @return the animation.
 * @since 1.0.0
 */
@DavilsInternal
public fun <T> Theme.tweenOf(duration: Duration, easing: Easing = motion.easings.standard): FiniteAnimationSpec<T> =
    motion.tweenOf(duration = duration, easing = easing)

/**
 * Animates like the spring [token], or jumps to the end when the motion of this theme is reduced.
 *
 * @param T the type of the animated value.
 * @param token the spring.
 * @return the animation.
 * @since 1.0.0
 */
@DavilsInternal
public fun <T> Theme.springOf(token: MotionSpring): FiniteAnimationSpec<T> = motion.springOf(token)

/**
 * Animates the change of a size: medium long and emphasized.
 *
 * @param T the type of the animated value.
 * @return the animation.
 * @since 1.0.0
 */
@DavilsInternal
public fun <T> Theme.sizeTransition(): FiniteAnimationSpec<T> =
    tweenOf(duration = motion.durations.medium, easing = motion.easings.emphasized)

/**
 * Animates the change of a color or an opacity: short and in the standard curve.
 *
 * @param T the type of the animated value.
 * @return the animation.
 * @since 1.0.0
 */
@DavilsInternal
public fun <T> Theme.fadeTransition(): FiniteAnimationSpec<T> =
    tweenOf(duration = motion.durations.short, easing = motion.easings.standard)

/**
 * Returns [duration] in whole milliseconds, as the animations of Compose take it.
 *
 * @param duration the duration.
 * @return the milliseconds.
 * @since 1.0.0
 */
@DavilsInternal
public fun millisOf(duration: Duration): Int = duration.inWholeMilliseconds.toInt()
