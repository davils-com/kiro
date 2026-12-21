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

package com.davils.kiro.ui.core.color

import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.should
import io.kotest.matchers.shouldBe

private const val NEAR_GREY: Float = 0.04f

private const val TINT: Int = 6

class ColorsTest : FunSpec({
    context("light") {
        val colors = Colors.light()

        test("uses the purple primary of the website") {
            hexDistance(actual = colors.accent.solid, expected = "#8200db") shouldBeLessThanOrEqual 1
        }

        test("tints its neutrals with a breath of violet and keeps them near grey") {
            val neutrals = listOf(colors.content.strong, colors.content.subtle, colors.fill.soft, colors.stroke.default)

            neutrals.forEach { neutral ->
                withClue("$neutral") {
                    (neutral.blue > neutral.green) shouldBe true
                    (neutral.red > neutral.green) shouldBe true
                    (neutral.blue - neutral.green < NEAR_GREY) shouldBe true
                }
            }
        }

        test("draws strong text near black, and borders and soft fills in a light grey") {
            hexDistance(actual = colors.content.strong, expected = "#0a0a0a") shouldBeLessThanOrEqual TINT
            hexDistance(actual = colors.stroke.default, expected = "#d9d9d9") shouldBeLessThanOrEqual TINT
            hexDistance(actual = colors.fill.soft, expected = "#f0f0f0") shouldBeLessThanOrEqual TINT
        }

        test("fills a critical surface in the color of critical text") {
            colors.status.critical.solid shouldBe colors.status.critical.content
        }

        test("tells the statuses apart by their content") {
            val status = colors.status
            val contents = listOf(status.info.content, status.success.content, status.warning.content)

            contents.toSet().size shouldBe contents.size
        }

        test("draws lines in the foreground at fourteen percent") {
            val fourteenPercent = 0.14f

            colors.stroke.hairline shouldBe colors.content.strong.copy(alpha = fourteenPercent)
        }
    }

    context("dark") {
        val colors = Colors.dark()

        test("uses a purple primary that stands out from the page") {
            hexDistance(actual = colors.accent.solid, expected = "#920cf0") shouldBeLessThanOrEqual 1
        }

        test("draws borders in white at ten percent") {
            val tenPercent = 0.1

            colors.stroke.default.alpha
                .toDouble() should nearCoordinate(tenPercent)
        }

        test("shares the brand color with the light colors") {
            colors.brand shouldBe Colors.light().brand
        }
    }
})
