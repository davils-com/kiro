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

package com.davils.kiro.ui.ai.artifact

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.ai.fixture.TAG
import com.davils.kiro.ui.ai.fixture.Themed
import com.davils.kiro.ui.ai.fixture.meterTheme
import com.davils.kiro.ui.ai.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Share
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Quarterly report"
private const val DESCRIPTION: String = "Generated from the sales data"
private const val BODY: String = "Revenue grew by a tenth."
private const val SHARE: String = "Share"

@OptIn(ExperimentalTestApi::class)
class ArtifactTest : FunSpec({
    val light = Theme.light()

    context("styles") {
        test("take their measures and colors from the theme") {
            val style = ArtifactStyles.Default.resolve(light)

            style.container shouldBe light.colors.surface.raised
            style.border shouldBe Border(width = light.borders.thin, color = light.colors.stroke.default)
            style.headerHorizontalPadding shouldBe light.sizes.md.padding
            style.headerVerticalPadding shouldBe light.spacing(steps = 2f)
            style.headerGap shouldBe light.sizes.md.gap
            style.contentPadding shouldBe light.sizes.md.padding
            style.dividerWidth shouldBe light.borders.thin
            style.titleColor shouldBe light.colors.content.strong
            style.descriptionColor shouldBe light.colors.content.subtle
            style.titleStyle.fontSize shouldBe light.typography.scale.sm.fontSize
        }

        test("name the actions in the language of the theme") {
            val english = ArtifactStyles.Default.resolve(light)
            val german = ArtifactStyles.Default.resolve(meterTheme(tag = "de"))

            listOf(english.copyLabel, english.downloadLabel, english.regenerateLabel, english.closeLabel)
                .joinToString(separator = ", ") shouldBe "Copy, Download, Regenerate, Close"
            listOf(german.copyLabel, german.downloadLabel, german.regenerateLabel, german.closeLabel)
                .joinToString(separator = ", ") shouldBe "Kopieren, Herunterladen, Neu erzeugen, Schließen"
        }
    }

    context("artifact") {
        test("shows its title as a heading, its description and its content") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Artifact(title = TITLE, description = DESCRIPTION) { Text(BODY) }
                    }
                }

                onNodeWithText(TITLE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
                onNodeWithText(DESCRIPTION).assertExists()
                onNodeWithText(BODY).assertExists()
            }
        }

        test("leaves an empty description out") {
            runComposeUiTest {
                setContent {
                    Themed {
                        Artifact(title = TITLE, modifier = Modifier.testTag(TAG)) { Text(BODY) }
                    }
                }

                onNodeWithText(DESCRIPTION).assertDoesNotExist()
            }
        }

        test("hands the common actions over by their names") {
            val used = runRecordingComposeUiTest(initial = emptyList<String>()) { record ->
                val clicks = mutableListOf<String>()
                setContent {
                    Themed {
                        Artifact(
                            title = TITLE,
                            actions = {
                                ArtifactCopyAction(onClick = { record(clicks.apply { add("copy") }.toList()) })
                                ArtifactDownloadAction(onClick = { record(clicks.apply { add("download") }.toList()) })
                                ArtifactRegenerateAction(onClick = { record(clicks.apply { add("again") }.toList()) })
                                ArtifactCloseAction(onClick = { record(clicks.apply { add("close") }.toList()) })
                            },
                        ) { Text(BODY) }
                    }
                }

                listOf("Copy", "Download", "Regenerate", "Close").forEach { name ->
                    onNodeWithContentDescription(name).performClick()
                }
            }

            used.joinToString(separator = " ") shouldBe "copy download again close"
        }

        test("takes any action in its slot") {
            val isShared = runRecordingComposeUiTest(initial = false) { record ->
                setContent {
                    Themed {
                        Artifact(
                            title = TITLE,
                            actions = {
                                ArtifactAction(icon = Lucide.Share, label = SHARE, onClick = { record(true) })
                            },
                        ) { Text(BODY) }
                    }
                }

                onNodeWithContentDescription(SHARE).performClick()
            }

            isShared shouldBe true
        }

        test("does not use a disabled action") {
            val isUsed = runRecordingComposeUiTest(initial = false) { record ->
                setContent {
                    Themed {
                        Artifact(
                            title = TITLE,
                            actions = {
                                ArtifactAction(
                                    icon = Lucide.Share,
                                    label = SHARE,
                                    onClick = { record(true) },
                                    enabled = false,
                                )
                            },
                        ) { Text(BODY) }
                    }
                }

                onNodeWithContentDescription(SHARE).performClick()
            }

            isUsed shouldBe false
        }

        test("shows a changed padding of its content") {
            runComposeUiTest {
                setContent {
                    Themed {
                        val changed = artifactStyle().copy(contentPadding = 40.dp)
                        Artifact(title = TITLE, style = changed) { Text(BODY, modifier = Modifier.testTag(TAG)) }
                    }
                }

                onNodeWithTag(TAG).getBoundsInRoot().left shouldBe 40.dp
            }
        }
    }
})
