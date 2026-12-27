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

package com.davils.kiro.ui.web.view

import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.ui.components.empty.emptyStyle
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.Globe
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.web.fixture.TAG
import com.davils.kiro.ui.web.fixture.Themed
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe

private const val RETRY: String = "Try again"
private const val MISSING: String = "There is no web engine on this device that this application can use."
private const val UNSUPPORTED: String =
    "This page cannot be opened here. If the application already runs in another window, close that one first."
private const val LOST: String = "The page did not load. Check the connection and try again."

private val reasons: Map<WebFailureReason, String> = mapOf(
    WebFailureReason.EngineMissing to MISSING,
    WebFailureReason.NativeAccessDenied to MISSING,
    WebFailureReason.Unsupported to UNSUPPORTED,
    WebFailureReason.NotAllowed to "This application does not open this address.",
    WebFailureReason.TooLarge to "The page is too large.",
    WebFailureReason.NotLoaded to LOST,
    WebFailureReason.NotTrusted to "The connection to this page is not secure.",
    WebFailureReason.ScriptFailed to LOST,
    WebFailureReason.TimedOut to LOST,
    WebFailureReason.Crashed to "The page stopped working.",
    WebFailureReason.Closed to LOST,
)

private val final: Set<WebFailureReason> = setOf(
    WebFailureReason.EngineMissing,
    WebFailureReason.NativeAccessDenied,
    WebFailureReason.NotAllowed,
    WebFailureReason.TooLarge,
)

class WebFailureViewTest : FunSpec({
    test("knows every reason") { reasons.keys shouldBe WebFailureReason.entries.toSet() }

    test("the keyboard brings the button into sight where there is little room") {
        runComposeUiTest {
            setContent {
                Themed {
                    WebFailureView(
                        failure = WebFailure(WebFailureReason.Crashed),
                        onRetry = {},
                        modifier = Modifier.size(width = 240.dp, height = 120.dp),
                    )
                }
            }
            val retry = onNodeWithText(RETRY)
            retry.assertIsNotDisplayed()
            retry.requestFocus()
            waitForIdle()
            retry.assertIsDisplayed()
        }
    }

    test("follows another style") {
        runComposeUiTest {
            setContent {
                Themed {
                    WebFailureView(
                        failure = WebFailure(WebFailureReason.Crashed),
                        onRetry = {},
                        modifier = Modifier.testTag(TAG),
                        icon = Lucide.Globe,
                        style = emptyStyle().copy(border = Border(width = 8.dp, color = Color.Red)),
                    )
                }
            }
            val image = onNodeWithTag(TAG).captureToImage()
            image.toPixelMap().buffer.toList() shouldContain Color.Red.toArgb()
        }
    }

    reasons.forEach { [reason, words] ->
        test("says why there is no page after $reason") {
            val retries = mutableListOf<WebFailureReason>()

            runComposeUiTest {
                setContent { Themed { WebFailureView(failure = WebFailure(reason), onRetry = { retries += reason }) } }
                onNodeWithText(words).assertExists()
                val buttons = onAllNodesWithText(RETRY)
                buttons.fetchSemanticsNodes().indices.forEach { index -> buttons[index].performClick() }
            }

            retries shouldBe listOf(reason).filter { failed -> failed !in final }
        }
    }
})
