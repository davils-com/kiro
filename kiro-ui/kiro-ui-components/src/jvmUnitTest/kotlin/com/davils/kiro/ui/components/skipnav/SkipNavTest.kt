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

package com.davils.kiro.ui.components.skipnav

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.formatsOf
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val LABEL: String = "Skip to content"
private const val NAVIGATION: String = "navigation"
private const val MAIN: String = "main"

@Composable
private fun Page(state: SkipNavState, style: SkipNavStyle? = null) {
    Column {
        SkipNavLink(state = state, style = style ?: skipNavStyle())
        Box(modifier = Modifier.size(40.dp).testTag(NAVIGATION).clickable(role = Role.Button) {})
        Box(modifier = Modifier.skipNavTarget(state)) {
            Box(modifier = Modifier.size(40.dp).testTag(MAIN).clickable(role = Role.Button) {})
        }
    }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.press(key: Key) {
    onAllNodes(isRoot())[0].performKeyInput { pressKey(key) }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
class SkipNavTest : FunSpec({
    val light = Theme.light()
    val styles = SkipNavStyles.Default

    context("styles") {
        test("are a control of the default size in the accent color") {
            val style = styles.resolve(light)

            style.height shouldBe light.sizes.md.height
            style.padding shouldBe light.sizes.md.padding
            style.offset shouldBe 8.dp
            style.colors.container.default shouldBe light.colors.accent.solid
            style.colors.container.hovered shouldBe light.colors.accent.hover
            style.colors.container.pressed shouldBe light.colors.accent.pressed
            style.colors.content.default shouldBe light.colors.accent.onSolid
        }

        test("name the link in the language of the theme") {
            styles.resolve(light).label shouldBe LABEL
            styles.resolve(light.copy(formats = formatsOf("de"))).label shouldBe "Zum Inhalt springen"
        }
    }

    context("skip link") {
        test("takes no space and cannot be seen until the Tab key reaches it") {
            runComposeUiTest {
                setContent { Themed { Page(state = rememberSkipNavState()) } }

                val link = onNodeWithText(LABEL)
                link.fetchSemanticsNode().boundsInRoot.isEmpty shouldBe true
                onNodeWithTag(NAVIGATION).getUnclippedBoundsInRoot().top shouldBe 0.dp
                press(Key.Tab)
                link.assertIsFocused()
                link.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                val shown = link.fetchSemanticsNode().boundsInRoot
                shown.isEmpty shouldBe false
                shown.left.shouldBe(expected = 8f)
                shown.height.shouldBe(expected = light.sizes.md.height.value)
                onNodeWithTag(NAVIGATION).getUnclippedBoundsInRoot().top shouldBe 0.dp
            }
        }

        test("moves the focus to the marked content when it is activated, past the navigation") {
            val hasFocus = runRecordingComposeUiTest(initial = false) { record ->
                val state = SkipNavState()
                setContent { Themed { Page(state = state) } }

                press(Key.Tab)
                press(Key.Enter)
                record(state.hasFocus)
                onNodeWithText(LABEL).assertIsNotFocused()
                onNodeWithText(LABEL).fetchSemanticsNode().boundsInRoot.isEmpty shouldBe true
                onNodeWithTag(NAVIGATION).assertIsNotFocused()
                press(Key.Tab)
                onNodeWithTag(MAIN).assertIsFocused()
            }

            hasFocus shouldBe true
        }

        test("shows a changed style and another text") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val state = rememberSkipNavState()
                        val changed = skipNavStyle().copy(offset = 20.dp, height = 50.dp)
                        Column {
                            SkipNavLink(state = state, style = changed, text = "Skip the menu")
                            Box(modifier = Modifier.size(40.dp).skipNavTarget(state))
                        }
                    }
                }

                press(Key.Tab)
                val shown = onNodeWithText("Skip the menu").fetchSemanticsNode().boundsInRoot
                shown.left.shouldBe(expected = 20f)
                shown.top.shouldBe(expected = 20f)
                shown.height.shouldBe(expected = 50f)
            }
        }
    }
})
