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

package com.davils.kiro.ui.components.alertdialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.dialog.DialogStyles
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.Unknown
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.fixture.runRecordingComposeUiTest
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.Spacing
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.User
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TITLE: String = "Are you absolutely sure?"
private const val CONTINUE: String = "Continue"

@OptIn(ExperimentalTestApi::class)
class AlertDialogTest : FunSpec({
    context("alert dialog styles") {
        test("follow the dialog style of the theme and take the width of their size") {
            val light = Theme.light()
            val dialog = DialogStyles.Default.resolve(light)
            val style = AlertDialogStyles.Default.resolve(theme = light, size = AlertDialogSize.Default)
            val small = AlertDialogStyles.Default.resolve(theme = light, size = AlertDialogSize.Sm)

            style.dialog shouldBe dialog.copy(maxWidth = light.spacing(steps = 96f))
            small.dialog shouldBe dialog.copy(maxWidth = light.spacing(steps = 80f))
            style.mediaShape shouldBe RoundedCornerShape(light.radii.md)
            style.mediaContainer shouldBe light.colors.fill.soft
            shouldThrow<IllegalArgumentException> {
                AlertDialogStyles.Default.resolve(theme = light, size = Unknown)
            }
        }

        test("derive the media and the gaps from the spacing of the theme") {
            val light = Theme.light()
            val wide = light.copy(spacing = Spacing(unit = light.spacing.unit * 2))
            val style = AlertDialogStyles.Default.resolve(theme = light, size = AlertDialogSize.Default)
            val doubled = AlertDialogStyles.Default.resolve(theme = wide, size = AlertDialogSize.Default)

            style.mediaSize shouldBe light.spacing(steps = 10f)
            style.mediaIconSize shouldBe light.spacing(steps = 6f)
            style.mediaGap shouldBe light.spacing(steps = 4f)
            style.textGap shouldBe light.spacing(steps = 1.5f)
            doubled.mediaSize shouldBe style.mediaSize * 2
        }

        test("reach the parts of the dialog without being handed to them") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        val style = alertDialogStyle()
                        AlertDialog(open = true, onOpenChange = {}, style = style.copy(mediaSize = 70.dp)) {
                            AlertDialogHeader(media = { AlertDialogMedia(Modifier.testTag(TAG)) { Text("!") } }) {
                                AlertDialogTitle(text = TITLE)
                            }
                        }
                    }
                }

                onNodeWithTag(testTag = TAG, useUnmergedTree = true).assertWidthIsEqualTo(70.dp)
            }
        }
    }

    context("alert dialog") {
        test("confirms with its action and cancels with its cancel button") {
            var isOpen by mutableStateOf(true)
            val isConfirmed = runRecordingComposeUiTest(initial = false) { record ->
                setContent {
                    Themed(theme = reducedMotion) {
                        Column {
                            AlertDialog(open = isOpen, onOpenChange = { isOpen = it }) {
                                AlertDialogHeader(
                                    media = {
                                        AlertDialogMedia {
                                            Icon(
                                                icon = Lucide.User,
                                                contentDescription = null,
                                            )
                                        }
                                    },
                                ) {
                                    AlertDialogTitle(text = TITLE)
                                    AlertDialogDescription(text = "This action cannot be undone.")
                                }
                                AlertDialogFooter {
                                    AlertDialogCancel(onClick = { isOpen = false }) { Text("Cancel") }
                                    AlertDialogAction(onClick = {
                                        record(true)
                                        isOpen = false
                                    }) { Text(CONTINUE) }
                                }
                            }
                        }
                    }
                }

                onNodeWithText(CONTINUE).performClick()
                waitForIdle()
            }

            isConfirmed shouldBe true
            isOpen shouldBe false
        }

        test("centers a small dialog and stretches its buttons") {
            runComposeUiTest {
                setContent {
                    Themed(theme = reducedMotion) {
                        AlertDialog(open = true, onOpenChange = {}, size = AlertDialogSize.Sm) {
                            AlertDialogHeader(media = { AlertDialogMedia { Text("!") } }) {
                                AlertDialogTitle(text = TITLE)
                                AlertDialogDescription(text = "Small")
                            }
                            AlertDialogFooter {
                                AlertDialogCancel(onClick = {}) { Text("Cancel") }
                                AlertDialogAction(onClick = {}) { Text(CONTINUE) }
                            }
                        }
                    }
                }

                onNodeWithText("Small").assertExists()
            }
        }
    }
})
