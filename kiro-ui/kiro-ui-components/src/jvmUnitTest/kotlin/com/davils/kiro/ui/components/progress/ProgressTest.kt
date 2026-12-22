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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.components.progress

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.comparables.shouldBeGreaterThan
import io.kotest.matchers.comparables.shouldBeLessThan
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.shouldBe
import kotlin.math.abs

private const val WIDTH: Int = 200

private const val TWO_THIRDS: Float = 0.666f

private val spaced: Formats = Formats(
    language = Language(
        tag = LanguageTag.of("de"),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = "p.latn.pct=#,##0\u00A0%"),
        regions = emptyMap(),
    ),
)

@OptIn(ExperimentalTestApi::class)
class ProgressTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take one step of the spacing as track and three as gap, in the small text of the scale") {
            val style = ProgressStyles.Default.resolve(light)

            style.trackHeight shouldBe light.spacing(1f)
            style.gap shouldBe light.spacing(steps = 3f)
            style.trackShape shouldBe CircleShape
            style.labelStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.valueStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("follow the unit of the spacing") {
            val wide = light.copy(spacing = light.spacing.copy(unit = light.spacing.unit * 2))

            ProgressStyles.Default.resolve(wide).trackHeight shouldBe light.spacing(2f)
        }
    }

    context("unknown progress") {
        fun inkOf(theme: Theme, wait: Long = 0L): List<Int> {
            val columns = mutableListOf<Int>()
            runComposeUiTest {
                mainClock.autoAdvance = false
                setContent {
                    Themed(theme = theme) {
                        Progress(value = null, modifier = Modifier.width(WIDTH.dp).testTag(TAG))
                    }
                }
                mainClock.advanceTimeBy(wait)
                val pixels = pixelsOf(TAG)
                val ink = theme.colors.accent.solid
                columns += (0 until pixels.width).filter { x -> pixels[x, pixels.height / 2] == ink }
            }
            return columns
        }

        test("slides its indicator through the track") {
            val early = inkOf(theme = light, wait = 400L)
            val late = inkOf(theme = light, wait = 800L)

            early.shouldNotBeEmpty()
            late.last() shouldBeGreaterThan early.last()
        }

        test("rests in the middle of the track with reduced motion") {
            val ink = inkOf(theme = reducedMotion)

            ink.size shouldBeInRange 1..WIDTH / 2
            abs(ink.first() + ink.last() - WIDTH) shouldBeLessThan 2
            inkOf(theme = reducedMotion, wait = 500L) shouldBe ink
        }
    }

    context("progress") {
        test("writes the rounded percentage as the language of the theme writes it") {
            runComposeUiTest {
                setContent {
                    Themed { Progress(value = TWO_THIRDS, isValueShown = true) }
                    Themed(theme = light.copy(formats = spaced)) {
                        Progress(value = TWO_THIRDS, isValueShown = true)
                    }
                }

                onNodeWithText("67%").assertExists()
                onNodeWithText("67\u00A0%").assertExists()
            }
        }
    }
})
