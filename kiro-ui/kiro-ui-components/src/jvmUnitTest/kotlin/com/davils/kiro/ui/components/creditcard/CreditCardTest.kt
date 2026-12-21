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

package com.davils.kiro.ui.components.creditcard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val NUMBER: String = "**** **** **** 4242"
private const val HOLDER: String = "Ada Lovelace"
private const val EXPIRY: String = "08/29"
private const val CODE: String = "***"
private const val NETWORK: String = "Kiro Pay"
private const val INSIDE: Int = 6
private const val HALF_WIDTH: Int = 100
private const val CARD: String = "Payment card"
private const val FRONT: String = "Front"
private const val BACK: String = "Back"

private fun spoken(text: String): SemanticsMatcher =
    SemanticsMatcher.expectValue(key = SemanticsProperties.StateDescription, expectedValue = text)

@Composable
private fun Card(state: CreditCardState = rememberCreditCardState(), style: CreditCardStyle = creditCardStyle()) {
    CreditCard(
        number = NUMBER,
        holder = HOLDER,
        expiry = EXPIRY,
        securityCode = CODE,
        modifier = Modifier.testTag(TAG),
        state = state,
        style = style,
    ) { Text(NETWORK) }
}

@OptIn(ExperimentalTestApi::class)
class CreditCardTest : FunSpec({
    val light = Theme.light()
    val styles = CreditCardStyles.Default

    context("styles") {
        test("have the proportions of a payment card and flat colors from the roles") {
            val style = styles.resolve(light)

            style.width shouldBe 320.dp
            style.aspectRatio.shouldBe(expected = 1.586f)
            style.container shouldBe light.colors.surface.raised
            style.border.color shouldBe light.colors.stroke.default
            style.contentColor shouldBe light.colors.content.strong
            style.labelColor shouldBe light.colors.content.subtle
            style.stripeColor shouldBe light.colors.content.strong
            style.signatureColor shouldBe light.colors.fill.soft
            style.numberStyle.fontFamily shouldBe light.typography.families.mono
            style.isFlipAnimated shouldBe true
        }

        test("fade instead of turning when the motion is reduced") {
            styles.resolve(reducedMotion).isFlipAnimated shouldBe false
        }

        test("name the card and its captions in the language of the theme") {
            val english = styles.resolve(light)
            val german = styles.resolve(light.copy(formats = formatsOf("de")))

            english.label shouldBe CARD
            english.frontLabel shouldBe FRONT
            english.backLabel shouldBe BACK
            english.holderLabel shouldBe "Card holder"
            english.expiryLabel shouldBe "Expires"
            english.securityCodeLabel shouldBe "Security code"
            german.label shouldBe "Zahlungskarte"
            german.backLabel shouldBe "Rückseite"
        }
    }

    context("credit card") {
        test("shows its front and is one toggle that says which side shows") {
            runComposeUiTest {
                setContent { Themed { Card() } }

                val card = onNodeWithContentDescription(CARD)
                card.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                card.assert(spoken(FRONT))
                card.assertIsOff()
                onNodeWithText(NUMBER).assertExists()
                onNodeWithText(HOLDER).assertExists()
                onNodeWithText(EXPIRY).assertExists()
                onNodeWithText(NETWORK).assertExists()
                onNodeWithText("Card holder").assertExists()
                onNodeWithText(CODE).assertDoesNotExist()
            }
        }

        test("turns to its back by a click and back to its front by the keys") {
            runComposeUiTest {
                setContent { Themed { Card() } }

                val card = onNodeWithTag(TAG)
                card.performClick()
                waitForIdle()
                card.assert(spoken(BACK))
                card.assertIsOn()
                onNodeWithText(CODE).assertExists()
                onNodeWithText("Security code").assertExists()
                onNodeWithText(NUMBER).assertDoesNotExist()
                card.requestFocus()
                card.performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
                card.assert(spoken(FRONT))
                card.performKeyInput { pressKey(Key.Spacebar) }
                waitForIdle()
                card.assert(spoken(BACK))
            }
        }

        test("fades to the other side when the motion is reduced and follows its state") {
            runComposeUiTest {
                val state = CreditCardState(isFlipped = true)
                setContent { Themed(theme = reducedMotion) { Card(state = state) } }

                onNodeWithText(CODE).assertExists()
                state.flip()
                waitForIdle()
                onNodeWithText(NUMBER).assertExists()
                onNodeWithText(CODE).assertDoesNotExist()
                state.toString() shouldBe "CreditCardState(isFlipped=false)"
            }
        }

        test("draws a changed style: its width and its color") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val base = creditCardStyle()
                        Card(style = base.copy(width = 200.dp, aspectRatio = 2f, container = Color.Red))
                    }
                }

                val card = onNodeWithTag(TAG)
                card.assertWidthIsEqualTo(200.dp)
                val pixels = card.captureToImage().toPixelMap()
                pixels.height shouldBe HALF_WIDTH
                pixels[pixels.width / 2, INSIDE] shouldBe Color.Red
            }
        }
    }
})
