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

package com.davils.kiro.platform.audio.fixture

import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.shouldBe
import kotlin.time.Duration

private const val REACH: Float = 0.0001f

internal fun Float.near(value: Float, reach: Float = REACH) {
    this shouldBe (value plusOrMinus reach)
}

internal fun Duration.near(other: Duration, reach: Long = 40) {
    val middle = other.inWholeMilliseconds
    inWholeMilliseconds shouldBeInRange middle - reach..middle + reach
}
