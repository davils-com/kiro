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

package com.davils.kiro.ui.ai.context

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.translation.core.number.Decimal
import com.davils.kiro.translation.core.number.Money
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.isShown
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val TITLE: String = "Context window"
private const val USED: Long = 53_760L
private const val MAX: Long = 128_000L
private const val WAIT: Long = 2_000L
private const val SHARE: Float = 0.42f

private val cost: Money = Money(amount = Decimal.of(text = "0.42"), currency = "USD")

private val usage: ContextUsage = ContextUsage(
    usedTokens = USED,
    maxTokens = MAX,
    inputTokens = 41_200L,
    outputTokens = 9_800L,
    reasoningTokens = 2_760L,
    cost = cost,
)

@OptIn(ExperimentalTestApi::class)
class ContextTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = ContextStyles.Default.resolve(light)

            style.triggerHeight shouldBe light.sizes.sm.height
            style.triggerPadding shouldBe light.sizes.sm.padding
            style.triggerGap shouldBe light.sizes.sm.gap
            style.ringSize shouldBe light.sizes.sm.icon
            style.ringThickness shouldBe light.borders.thick
            style.cardWidth shouldBe light.spacing(steps = 64f)
            style.cardGap shouldBe light.spacing(steps = 2f)
            style.normalColor shouldBe light.colors.accent.solid
            style.warningColor shouldBe light.colors.status.warning.solid
            style.criticalColor shouldBe light.colors.status.critical.solid
            style.labelColor shouldBe light.colors.content.subtle
            style.dividerWidth shouldBe light.borders.thin
        }

        test("write the numbers and the texts in the language of the theme") {
            val english = ContextStyles.Default.resolve(light)
            val german = ContextStyles.Default.resolve(meterTheme(tag = "de"))

            english.percent(SHARE) shouldBe "42%"
            english.usage(USED, MAX) shouldBe "53,760 of 128,000 tokens"
            english.summary(SHARE, USED, MAX) shouldBe "42% used, 53,760 of 128,000 tokens"
            val money = Money(amount = Decimal.of(text = "1.5"), currency = "USD")
            english.cost(money) shouldBe light.formats.currency(money)
            german.title shouldBe "Kontextfenster"
            german.usage(USED, MAX) shouldContain " von "
            listOf(german.inputLabel, german.outputLabel, german.reasoningLabel, german.cacheLabel, german.costLabel)
                .joinToString(separator = ", ") shouldBe "Eingabe, Ausgabe, Nachdenken, Cache, Kosten"
        }
    }

    context("context") {
        test("names itself and says the use") {
            runComposeUiTest {
                setContent { Themed { Context(usage = usage, modifier = Modifier.testTag(TAG)) } }

                onNodeWithContentDescription(TITLE).assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.StateDescription,
                        expectedValue = "42% used, 53,760 of 128,000 tokens",
                    ),
                )
                onNodeWithContentDescription(TITLE).assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.ProgressBarRangeInfo,
                        expectedValue = ProgressBarRangeInfo(current = USED.toFloat() / MAX, range = 0f..1f),
                    ),
                )
            }
        }

        test("opens its card with the parts and the cost while the pointer is over it") {
            runComposeUiTest {
                setContent { Themed { Context(usage = usage, modifier = Modifier.testTag(TAG)) } }

                onNodeWithText(TITLE).assertDoesNotExist()
                onNodeWithTag(TAG).performMouseInput { moveTo(center) }
                waitUntil(timeoutMillis = WAIT) { isShown(hasText(TITLE)) }
                val texts = listOf("Input", "41,200", "Output", "9,800", "Reasoning", "2,760", "Cost")
                (texts + light.formats.currency(cost)).forEach { text ->
                    onNodeWithText(text).assertExists()
                }
                onNodeWithText("Cache").assertDoesNotExist()
            }
        }

        test("opens its card when the keyboard reaches it") {
            runComposeUiTest {
                setContent { Themed { Context(usage = ContextUsage(usedTokens = USED, maxTokens = MAX)) } }

                onNodeWithContentDescription(TITLE).requestFocus()
                waitUntil(timeoutMillis = WAIT) { isShown(hasText(TITLE)) }
                onNodeWithText("53,760 of 128,000 tokens").assertExists()
                onNodeWithText("Input").assertDoesNotExist()
            }
        }

        test("shows a changed color of the ring") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Context(
                            usage = ContextUsage(usedTokens = MAX, maxTokens = MAX),
                            modifier = Modifier.testTag(TAG),
                            style = contextStyle().copy(criticalColor = Color.Red),
                        )
                    }
                }

                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                val colors = (0 until pixels.width).flatMap { x -> (0 until pixels.height).map { y -> pixels[x, y] } }
                colors shouldContain Color.Red
            }
        }

        test("leaves the card shut for a style without delay until asked") {
            val style = ContextStyles.Default.resolve(light)

            style.card.container shouldBe Color.Transparent
            style.summary(0f, 0L, MAX) shouldContain "0%"
        }
    }
})
