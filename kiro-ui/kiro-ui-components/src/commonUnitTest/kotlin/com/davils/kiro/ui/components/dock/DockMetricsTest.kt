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

package com.davils.kiro.ui.components.dock

import androidx.compose.animation.core.LinearEasing
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val RESTING: Int = 100
private const val PADDING: Float = 8f

class DockMetricsTest : FunSpec({
    val metrics = DockMetrics(
        magnifier = DockMagnifier(magnification = 2f, reach = 0f, curve = LinearEasing),
        centers = listOf(element = 20f),
        resting = RESTING,
        cross = 0,
        gap = 0,
        padding = PADDING,
    )

    test("measures the pointer from the start of the items, also in a mirrored layout") {
        metrics.along(x = 28f, isMirrored = false).shouldBe(expected = 20f)
        metrics.along(x = 28f, isMirrored = true).shouldBe(expected = 80f)
    }

    test("gives the distance of the pointer to an item, and none without a pointer") {
        metrics.distanceTo(index = 0, pointer = 50f).shouldBe(expected = 30f)
        metrics.distanceTo(index = 0, pointer = null) shouldBe null
    }
})
