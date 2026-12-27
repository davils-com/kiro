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

package com.davils.kiro.ui.ai.confirmation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.rest
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonStyles
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.accessibility.Announcer
import com.davils.kiro.ui.core.accessibility.LocalAnnouncer
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val REQUEST: String = "Delete the branch release/2.3"
private const val APPROVE: String = "Approve"
private const val REJECT: String = "Reject"

@OptIn(ExperimentalTestApi::class)
class ConfirmationTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their card from the surfaces, the radii and the spacing of the theme") {
            val style = ConfirmationStyles.Default.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.padding shouldBe light.spacing(steps = 4f)
            style.gap shouldBe light.spacing(steps = 2f)
            style.iconSize shouldBe light.sizes.sm.icon
            style.iconColor shouldBe light.colors.status.warning.content
            style.approvedColor shouldBe light.colors.status.success.content
            style.rejectedColor shouldBe light.colors.status.critical.content
            style.approveButton shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Default, ButtonSize.Sm)
            style.rejectButton shouldBe ButtonStyles.Default.resolve(light, ButtonVariant.Outline, ButtonSize.Sm)
        }

        test("are named in the language of the theme") {
            val style = ConfirmationStyles.Default.resolve(light)
            val german = ConfirmationStyles.Default.resolve(reasoningTheme(tag = "de"))

            style.title shouldBe "Approval required"
            listOf(style.approveLabel, style.rejectLabel).joinToString(separator = " ") shouldBe "$APPROVE $REJECT"
            german.approvedLabel shouldBe "Freigegeben"
            german.rejectedLabel shouldBe "Abgelehnt"
        }
    }

    context("confirmation") {
        test("hands the decision over and says it once it shows") {
            var decision by mutableStateOf<Decision?>(null)
            val said = runRecordingComposeUiTest(initial = "") { record ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalAnnouncer provides Announcer { text, _ -> record(text) }) {
                            Confirmation(request = REQUEST, decision = decision, onDecide = { made -> decision = made })
                        }
                    }
                }

                onNodeWithText(REQUEST).assertExists()
                rest()
                onNodeWithText(APPROVE).performClick()
                waitForIdle()
                onNodeWithText(APPROVE).assertDoesNotExist()
                onNodeWithText("Approved", useUnmergedTree = true).assertExists()
            }

            decision shouldBe Decision.Approved
            said shouldBe "Approved"
        }

        test("rejects and shows the details and changed texts") {
            var decision by mutableStateOf<Decision?>(null)
            runComposeUiTest {
                setContent {
                    Themed {
                        Confirmation(
                            request = REQUEST,
                            decision = decision,
                            onDecide = { made -> decision = made },
                            style = confirmationStyle().copy(rejectLabel = "Deny", rejectedLabel = "Denied"),
                            details = { Text("git push --delete", modifier = Modifier.testTag(TAG)) },
                        )
                    }
                }

                onNodeWithTag(TAG).assertExists()
                rest()
                onNodeWithText("Deny").performClick()
                waitForIdle()
                onNodeWithText("Denied", useUnmergedTree = true).assertExists()
            }

            decision shouldBe Decision.Rejected
        }
    }
})
