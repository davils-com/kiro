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

package com.davils.kiro.ui.components.primitive.number

import com.davils.kore.core.annotation.DavilsInternal

/**
 * Keeps this number inside [range], where one that is no number counts as the start of the range. An empty range keeps
 * nothing back.
 *
 * @param range the range to stay in.
 * @return the number inside the range.
 * @since 1.0.0
 */
@DavilsInternal
public fun Float.within(range: ClosedFloatingPointRange<Float>): Float {
    val known = takeUnless { isNaN() } ?: range.start
    return known.takeIf { range.isEmpty() } ?: known.coerceIn(range)
}

/**
 * Keeps this number between `0` and `1`, where one that is no number counts as `0`.
 *
 * @return the number as a fraction.
 * @since 1.0.0
 */
@DavilsInternal
public fun Float.fraction(): Float = within(0f..1f)
