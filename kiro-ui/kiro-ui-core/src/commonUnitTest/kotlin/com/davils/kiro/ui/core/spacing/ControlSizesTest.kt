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

package com.davils.kiro.ui.core.spacing

import androidx.compose.ui.unit.dp
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val scales: List<Float> = listOf(0.7f, 0.85f, 0.93f, 1f, 1.07f, 1.2f, 1.5f)

class ControlSizesTest : FunSpec({
    context("the sizes of the controls") {
        test("are the regular measures of Kiro by default") {
            val sizes = ControlSizes.from()

            sizes.density shouldBe ControlDensity.Regular
            listOf(sizes.xs, sizes.sm, sizes.md, sizes.lg).map { size -> size.height } shouldBe
                listOf(24.dp, 28.dp, 32.dp, 36.dp)
            sizes.md shouldBe ControlSize(height = 32.dp, padding = 10.dp, gap = 6.dp, icon = 16.dp)
        }

        test("shrink and grow with the density and keep their icons and gaps") {
            val compact = ControlSizes.from(density = ControlDensity.Compact)
            val comfortable = ControlSizes.from(density = ControlDensity.Comfortable)

            compact.md.height shouldBe 28.dp
            compact.md.padding shouldBe 8.dp
            comfortable.md.height shouldBe 38.dp
            comfortable.lg.height shouldBe 44.dp
            compact.md.icon shouldBe comfortable.md.icon
            compact.md.gap shouldBe comfortable.md.gap
        }

        test("keep every height a whole, even number at any density") {
            scales.forEach { scale ->
                val sizes = ControlSizes.from(density = ControlDensity(scale = scale))

                listOf(sizes.xs, sizes.sm, sizes.md, sizes.lg).forEach { size ->
                    size.height.value % 2f shouldBe 0f
                }
            }
        }
    }

    context("a density") {
        test("takes only a positive, finite scale") {
            listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY).forEach { scale ->
                shouldThrow<IllegalArgumentException> { ControlDensity(scale = scale) }
            }
        }

        test("orders the densities of Kiro from compact to comfortable") {
            val scales = listOf(ControlDensity.Compact, ControlDensity.Regular, ControlDensity.Comfortable).map {
                it.scale
            }

            scales shouldBe scales.sorted()
            ControlDensity.Regular.scale shouldBe 1f
        }
    }
})
