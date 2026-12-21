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

package com.davils.kiro.ui.effects.ticker

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.effects.fixture.TAG
import com.davils.kiro.ui.effects.fixture.Themed
import com.davils.kiro.ui.effects.fixture.animated
import com.davils.kiro.ui.effects.fixture.countOf
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Star
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val SYMBOL: String = "KIRO"
private const val PRICE: Double = 128.4
private const val RISE: Double = 0.0125
private const val FALL: Double = -0.008
private const val HALFWAY: Long = 120L
private const val SETTLED: Long = 2_000L
private const val FALLING: String = "falling"
private const val STARRED: String = "starred"

@OptIn(ExperimentalTestApi::class)
class TickerTest : FunSpec({
    test("the default style takes its colors, its sizes and its motion from the theme") {
        val theme = Theme.light()
        val style = defaultTickerStyle(theme)
        style.gap shouldBe theme.sizes.sm.gap
        style.iconSize shouldBe theme.sizes.sm.icon
        style.symbolColor shouldBe theme.colors.content.strong
        style.risingColor shouldBe theme.colors.status.success.content
        style.fallingColor shouldBe theme.colors.status.critical.content
        style.steadyColor shouldBe theme.colors.content.subtle
        style.price(PRICE) shouldBe "128.40"
        defaultTickerStyle(theme) shouldBe style
    }

    test("says its symbol, its price and its change in one sentence") {
        runComposeUiTest {
            setContent {
                Themed {
                    Column {
                        Ticker(symbol = SYMBOL, price = PRICE, modifier = Modifier.testTag(TAG), change = RISE)
                        Ticker(symbol = SYMBOL, price = PRICE, modifier = Modifier.testTag(FALLING), change = FALL)
                        Ticker(symbol = SYMBOL, price = PRICE, modifier = Modifier.testTag("steady"), change = 0.0)
                        Ticker(symbol = SYMBOL, price = PRICE, modifier = Modifier.testTag("plain"))
                    }
                }
            }
            onNodeWithTag(TAG).assertContentDescriptionEquals("KIRO: 128.40, up +1.25%")
            onNodeWithTag(FALLING).assertContentDescriptionEquals("KIRO: 128.40, down -0.80%")
            onNodeWithTag("steady").assertContentDescriptionEquals("KIRO: 128.40, unchanged")
            onNodeWithTag("plain").assertContentDescriptionEquals("KIRO: 128.40")
        }
    }

    test("rolls its digits to a new price and rests on it") {
        runComposeUiTest {
            var price by mutableDoubleStateOf(PRICE)
            mainClock.autoAdvance = false
            setContent {
                Themed(theme = animated) { Ticker(symbol = SYMBOL, price = price, modifier = Modifier.testTag(TAG)) }
            }
            mainClock.advanceTimeBy(SETTLED)
            val ink = animated.colors.content.default
            val before = onNodeWithTag(TAG).countOf(ink)
            price = PRICE * 2 + 1
            mainClock.advanceTimeBy(HALFWAY)
            val rolling = onNodeWithTag(TAG).countOf(ink)
            mainClock.advanceTimeBy(SETTLED)
            val after = onNodeWithTag(TAG).countOf(ink)
            before shouldBeGreaterThan 0
            rolling shouldNotBe after
            after shouldBeGreaterThan 0
        }
    }

    test("shows a changed style and changed icons") {
        runComposeUiTest {
            setContent {
                Themed {
                    val style = tickerStyle()
                    Column {
                        Ticker(
                            symbol = SYMBOL,
                            price = PRICE,
                            modifier = Modifier.testTag(TAG),
                            change = RISE,
                            style = style.copy(priceColor = Color.Red, risingColor = Color.Blue),
                        )
                        Ticker(
                            symbol = SYMBOL,
                            price = PRICE,
                            modifier = Modifier.testTag(STARRED),
                            change = FALL,
                            style = style.copy(fallingIcon = Lucide.Star, fallingColor = Color.Blue),
                        )
                        Ticker(
                            symbol = SYMBOL,
                            price = PRICE,
                            modifier = Modifier.testTag(FALLING),
                            change = FALL,
                            style = style.copy(fallingColor = Color.Blue),
                        )
                    }
                }
            }
            onNodeWithTag(TAG).countOf(Color.Red) shouldBeGreaterThan 0
            onNodeWithTag(TAG).countOf(Color.Blue) shouldBeGreaterThan 0
            val starred = onNodeWithTag(STARRED).countOf(Color.Blue)
            starred shouldNotBe onNodeWithTag(FALLING).countOf(Color.Blue)
        }
    }
})
