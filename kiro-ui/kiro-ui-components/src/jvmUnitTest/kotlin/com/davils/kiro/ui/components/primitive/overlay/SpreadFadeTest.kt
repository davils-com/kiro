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

package com.davils.kiro.ui.components.primitive.overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.pixelsOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.floats.plusOrMinus
import io.kotest.matchers.shouldBe

private const val HALF: Float = 0.5f
private const val TOLERANCE: Float = 0.02f
private const val OUTSIDE: Int = 15
private const val INSIDE: Int = 40

@OptIn(ExperimentalTestApi::class)
private fun faded(alpha: Float): PixelMap {
    var pixels: PixelMap? = null
    runComposeUiTest {
        setContent {
            Themed {
                val page = Modifier.testTag(TAG).size(80.dp)
                Box(modifier = page.background(Color.White).padding(20.dp)) {
                    Box(
                        modifier = Modifier
                            .spreadFade { alpha }
                            .size(40.dp)
                            .drawBehind {
                                val reach = 10.dp.toPx()
                                drawRect(
                                    color = Color.Black,
                                    topLeft = Offset(x = -reach, y = -reach),
                                    size = Size(width = size.width + reach * 2, height = size.height + reach * 2),
                                )
                            },
                    )
                }
            }
        }
        pixels = pixelsOf(TAG)
    }
    return checkNotNull(pixels)
}

class SpreadFadeTest : FunSpec({
    context("fading an overlay") {
        test("fades what it draws around itself, such as a shadow, together with the rest") {
            val pixels = faded(HALF)

            pixels[INSIDE, INSIDE].red shouldBe (HALF plusOrMinus TOLERANCE)
            pixels[OUTSIDE, INSIDE].red shouldBe (HALF plusOrMinus TOLERANCE)
        }

        test("draws nothing at the start and everything at the end") {
            faded(alpha = 0f)[OUTSIDE, INSIDE] shouldBe Color.White
            faded(alpha = 1f)[OUTSIDE, INSIDE] shouldBe Color.Black
        }
    }
})
