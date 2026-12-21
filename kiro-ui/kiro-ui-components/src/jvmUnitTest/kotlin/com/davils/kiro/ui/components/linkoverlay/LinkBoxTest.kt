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

package com.davils.kiro.ui.components.linkoverlay

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.state.StateValue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LINK: String = "Read the release notes"
private const val INNER: String = "inner"
private const val CORNER: Float = 3f
private const val EDGE: Int = 5

@Composable
private fun Article(log: (String) -> Unit) {
    LinkBox(modifier = Modifier.testTag(TAG)) {
        LinkOverlay(text = LINK, onClick = { log(LINK) })
        Text("Everything that changed in this release.")
        Box(modifier = Modifier.size(30.dp).testTag(INNER).clickable(role = Role.Button) { log(INNER) })
    }
}

@OptIn(ExperimentalTestApi::class)
class LinkBoxTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("are a raised surface whose hover and pressed colors come from the fill roles") {
            val style = LinkBoxStyles.Default.resolve(light)

            style.colors.container.default shouldBe light.colors.surface.raised
            style.colors.container.hovered shouldBe light.colors.fill.hover
            style.colors.container.pressed shouldBe light.colors.fill.pressed
            style.colors.border.default shouldBe light.colors.stroke.default
            style.borderWidth shouldBe light.borders.thin
            style.padding shouldBe 16.dp
            style.gap shouldBe 8.dp
            style.linkColor shouldBe light.colors.content.strong
            style.linkHeight shouldBe light.sizes.xs.height
            style.isUnderlinedOnHover shouldBe true
        }
    }

    context("link box") {
        test("activates its link by a click anywhere in the box") {
            val clicked = runLoggingComposeUiTest<String> { log ->
                setContent { Themed { Article(log = log) } }

                val box = onNodeWithTag(TAG)
                box.performTouchInput { click(Offset(x = width - CORNER, y = CORNER)) }
                onNodeWithText("Everything that changed in this release.").performTouchInput { click() }
                onNodeWithText(LINK).performClick()
            }

            clicked shouldBe listOf(LINK, LINK, LINK)
        }

        test("leaves a control in its content a control of its own") {
            val clicked = runLoggingComposeUiTest<String> { log ->
                setContent { Themed { Article(log = log) } }

                onNodeWithTag(INNER).performClick()
            }

            clicked shouldBe listOf(INNER)
        }

        test("adds one button named by the text of its link, which the keys activate") {
            val clicked = runLoggingComposeUiTest<String> { log ->
                setContent { Themed { Article(log = log) } }

                onAllNodes(hasClickAction()).fetchSemanticsNodes().size shouldBe 2
                val link = onNodeWithText(LINK)
                link.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                link.assertHeightIsEqualTo(24.dp)
                link.requestFocus()
                link.performKeyInput { pressKey(Key.Enter) }
            }

            clicked shouldBe listOf(LINK)
        }

        test("only holds its content without a link") {
            runComposeUiTest {
                setContent {
                    Themed { LinkBox(modifier = Modifier.testTag(TAG)) { Text("Nothing to open") } }
                }

                onNodeWithTag(TAG).assertHasNoClickAction()
                onAllNodes(hasClickAction()).fetchSemanticsNodes().size shouldBe 0
            }
        }

        test("draws a changed style: the color of the box") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val base = linkBoxStyle()
                        val changed = base.copy(
                            colors = base.colors.copy(container = StateValue(default = Color.Red)),
                            padding = 20.dp,
                        )
                        LinkBox(modifier = Modifier.testTag(TAG), style = changed) {
                            Box(modifier = Modifier.size(10.dp))
                        }
                    }
                }

                val box = onNodeWithTag(TAG)
                box.assertHeightIsEqualTo(50.dp)
                val pixels = box.captureToImage().toPixelMap()
                pixels[EDGE, pixels.height / 2] shouldBe Color.Red
            }
        }
    }
})
