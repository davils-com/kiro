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

package com.davils.kiro.ui.ai.sources

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.reasoningTheme
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HEADER: String = "Sources used: 2"
private const val GUIDE: String = "Kotlin guide"
private const val COUNT: Int = 3
private val sources: List<Source> = listOf(
    Source(title = GUIDE, address = "kotlinlang.org/docs", description = "", quote = ""),
    Source(title = "Compose", address = "developer.android.com/compose", description = "", quote = ""),
)

@OptIn(ExperimentalTestApi::class)
class SourcesTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures from the controls and the spacing of the theme") {
            val style = SourcesStyles.Default.resolve(light)

            style.iconSize shouldBe light.sizes.sm.icon
            style.linkGap shouldBe light.sizes.sm.gap
            style.listGap shouldBe light.spacing(steps = 2f)
            style.indent shouldBe light.sizes.sm.icon + light.sizes.sm.gap
            style.linkColor shouldBe light.colors.accent.content
            style.addressColor shouldBe light.colors.content.subtle
            style.disclosure.chevronSize shouldBe light.sizes.sm.icon
        }

        test("name the number of sources in the language of the theme") {
            SourcesStyles.Default.resolve(light).title(COUNT) shouldBe "Sources used: 3"
            SourcesStyles.Default.resolve(reasoningTheme(tag = "de")).title(COUNT) shouldBe "Verwendete Quellen: 3"
        }
    }

    context("sources") {
        test("show the links once the header opened them and hand a clicked one over") {
            var isExpanded by mutableStateOf(false)
            val opened = runRecordingComposeUiTest<Source?>(initial = null) { record ->
                setContent {
                    Themed {
                        Sources(
                            sources = sources,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                            onSourceClick = record,
                        )
                    }
                }

                onNodeWithText(GUIDE).assertDoesNotExist()
                onNodeWithText(HEADER).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Expand))
                onNodeWithText(HEADER).performClick()
                waitForIdle()
                onNodeWithText(HEADER).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
                onNodeWithText(GUIDE).performMouseInput { moveTo(center) }
                onNodeWithText(GUIDE).performClick()
            }

            isExpanded shouldBe true
            opened shouldBe sources.first()
        }

        test("open and close with the keyboard") {
            var isExpanded by mutableStateOf(false)
            runComposeUiTest {
                setContent {
                    Themed {
                        Sources(
                            sources = sources,
                            expanded = isExpanded,
                            onExpandedChange = { open -> isExpanded = open },
                            onSourceClick = {},
                        )
                    }
                }

                onNodeWithText(HEADER).requestFocus()
                onNodeWithText(HEADER).performKeyInput { pressKey(Key.Enter) }
                waitForIdle()
            }

            isExpanded shouldBe true
        }

        test("show a changed header text and indent") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = sourcesStyle().copy(title = { count -> "Read $count" }, indent = 40.dp)
                        Sources(
                            sources = sources,
                            expanded = true,
                            onExpandedChange = {},
                            onSourceClick = {},
                            modifier = Modifier.testTag(TAG),
                            style = changed,
                        )
                    }
                }

                onNodeWithText("Read 2").assertExists()
                val start = onNodeWithText(GUIDE).getBoundsInRoot().left
                start shouldBe 40.dp
            }
        }
    }
})
