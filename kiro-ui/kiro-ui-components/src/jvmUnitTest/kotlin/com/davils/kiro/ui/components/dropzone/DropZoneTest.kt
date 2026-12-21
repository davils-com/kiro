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

@file:OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class, InternalComposeUiApi::class)

package com.davils.kiro.ui.components.dropzone

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferAction
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kiro.ui.transfer.content.transferKey
import com.davils.kiro.ui.transfer.drag.DropFilter
import com.davils.kiro.ui.transfer.drag.accepting
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.awt.datatransfer.StringSelection

private const val TITLE: String = "Drop it here"

private const val OVER: String = "Release to drop it"

private const val REFUSED: String = "This cannot be used here"

private const val DESCRIPTION: String = "or paste it here"

private const val NUMBER: Int = 7

private const val PROBE: Int = 12

private const val WAIT_MILLIS: Long = 3500

private val Number = transferKey<Int>("number")

private fun ComposeUiTest.textDrop(): DragAndDropEvent {
    val area = onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot
    return DragAndDropEvent(DragAndDropTransferAction.Copy, StringSelection("text"), area.center)
}

private fun ComposeUiTest.show(
    clipboard: TransferClipboardMock = TransferClipboardMock(),
    accepts: DropFilter = accepting(TransferKind.Text),
    state: DropZoneState = DropZoneState(),
    enabled: () -> Boolean = { true },
    onBrowse: (() -> Unit)? = null,
    onTransfer: (TransferContent) -> Boolean,
) {
    setContent {
        Themed(reducedMotion) {
            CompositionLocalProvider(LocalTransferClipboard provides clipboard) {
                DropZone(
                    accepts = accepts,
                    onTransfer = onTransfer,
                    modifier = Modifier.testTag(TAG),
                    state = state,
                    enabled = enabled(),
                    onBrowse = onBrowse,
                )
            }
        }
    }
    waitForIdle()
}

private fun ComposeUiTest.paste() {
    onNodeWithTag(TAG).requestFocus()
    onNodeWithTag(TAG).assertIsFocused()
    onNodeWithTag(TAG).performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.V) } }
    waitForIdle()
}

class DropZoneTest : FunSpec({
    context("a drop zone") {
        test("shows what is dragged over it and takes it") {
            val taken = mutableListOf<String?>()
            runComposeUiTest {
                show { content -> taken.add(content.text) }
                onNodeWithText(TITLE, useUnmergedTree = true).assertExists()
                onNodeWithText(DESCRIPTION, useUnmergedTree = true).assertExists()
                val root = (this as SkikoComposeUiTest).scene.rootDragAndDropNode
                val event = textDrop()

                root.acceptDragAndDropTransfer(event) shouldBe true
                root.onStarted(event)
                waitForIdle()
                onNodeWithText(TITLE, useUnmergedTree = true).assertExists()
                root.onEntered(event)
                root.onMoved(event)
                waitForIdle()
                onNodeWithText(OVER, useUnmergedTree = true).assertExists()
                root.onDrop(event) shouldBe true
                root.onEnded(event)
                waitForIdle()
                onNodeWithText(TITLE, useUnmergedTree = true).assertExists()
            }
            taken shouldBe listOf("text")
        }

        test("takes what is pasted with the keys and by a screen reader") {
            val taken = mutableListOf<Int?>()
            val clipboard = TransferClipboardMock(content = transferContent { value(Number, NUMBER) })
            runComposeUiTest {
                show(clipboard = clipboard, accepts = accepting(Number)) { content -> taken.add(content[Number]) }
                paste()
                onNodeWithTag(TAG).performSemanticsAction(SemanticsActions.PasteText)
                waitForIdle()
            }
            taken shouldBe listOf(NUMBER, NUMBER)
        }

        test("shows for a moment that it refused a content") {
            val state = DropZoneState()
            val clipboard = TransferClipboardMock(content = transferContent { text("no") })
            runComposeUiTest {
                show(clipboard = clipboard, state = state) { false }
                paste()
                onNodeWithText(REFUSED, useUnmergedTree = true).assertExists()
                mainClock.advanceTimeBy(WAIT_MILLIS)
                waitForIdle()
                onNodeWithText(TITLE, useUnmergedTree = true).assertExists()
                runOnIdle { state.refuse() }
                waitForIdle()
                onNodeWithText(REFUSED, useUnmergedTree = true).assertExists()
            }
        }

        test("refuses a clipboard without anything it takes") {
            val clipboard = TransferClipboardMock(content = transferContent { value(Number, NUMBER) })
            runComposeUiTest {
                show(clipboard = clipboard, accepts = accepting(transferKey<String>("other"))) { true }
                paste()
                onNodeWithText(REFUSED, useUnmergedTree = true).assertExists()
            }
        }

        test("opens a choice when it is clicked, and nothing while it is disabled") {
            val clicks = mutableListOf<DropZoneStatus>()
            var isEnabled by mutableStateOf(true)
            runComposeUiTest {
                show(enabled = { isEnabled }, onBrowse = { clicks += DropZoneStatus.Idle }) { true }
                onNodeWithText("or click to choose, or paste it", useUnmergedTree = true).assertExists()
                onNodeWithTag(TAG).performClick()
                isEnabled = false
                waitForIdle()
                onNodeWithTag(TAG).assertIsNotEnabled()
                onNodeWithTag(TAG).performClick()
                val root = (this as SkikoComposeUiTest).scene.rootDragAndDropNode
                root.acceptDragAndDropTransfer(textDrop()) shouldBe false
            }
            clicks.size shouldBe 1
        }
    }

    context("the look of a drop zone") {
        test("follows its style") {
            val container = Color(red = 10, green = 200, blue = 30)
            runComposeUiTest {
                setContent {
                    Themed(reducedMotion) {
                        val style = dropZoneStyle()
                        DropZone(
                            accepts = accepting(TransferKind.Files),
                            onTransfer = { true },
                            modifier = Modifier.testTag(TAG),
                            style = style.copy(idle = style.idle.copy(container = container)),
                            content = { DropZoneDescription(text = "Invoices") },
                        )
                    }
                }
                waitForIdle()
                onNodeWithText("Invoices", useUnmergedTree = true).assertExists()
                val image = onNodeWithTag(TAG).captureToImage()
                val pixels = image.toPixelMap()
                pixels[image.width / 2, PROBE] shouldBe container
            }
        }

        test("has a slot for its parts") {
            runComposeUiTest {
                setContent {
                    Themed(reducedMotion) {
                        DropZone(
                            accepts = accepting(TransferKind.Files),
                            onTransfer = { true },
                        ) {
                            Text("slot $status")
                            DropZoneTitle(text = "title $isBrowsable")
                        }
                    }
                }
                waitForIdle()
                onNodeWithText("slot Idle", useUnmergedTree = true).assertExists()
                onNodeWithText("title false", useUnmergedTree = true).assertExists()
                onNodeWithText(TITLE, useUnmergedTree = true).assertDoesNotExist()
            }
        }

        test("derives its lengths from the spacing and its hover from the soft fill") {
            val light = Theme.light()
            val style = DropZoneStyles.Default.resolve(light)

            style.minHeight shouldBe light.spacing(steps = 40f)
            style.padding shouldBe light.spacing(steps = 6f)
            style.gap shouldBe light.spacing(steps = 2f)
            style.dash shouldBe light.spacing(steps = 1f)
            style.iconSize shouldBe light.spacing(steps = 6f)
            style.outlineWidth shouldBe light.borders.thin
            style.hovered.container shouldBe light.colors.fill.soft
        }

        test("has colors for every state") {
            val style = DropZoneStyles.Default.resolve(Theme.light())
            style.colorsOf(status = DropZoneStatus.Idle, isHovered = false) shouldBe style.idle
            style.colorsOf(status = DropZoneStatus.Idle, isHovered = true) shouldBe style.hovered
            style.colorsOf(status = DropZoneStatus.Active, isHovered = true) shouldBe style.active
            style.colorsOf(status = DropZoneStatus.Over, isHovered = true) shouldBe style.over
            style.colorsOf(status = DropZoneStatus.Refused, isHovered = true) shouldBe style.refused
            style.colorsOf(status = DropZoneStatus.Disabled, isHovered = true) shouldBe style.idle
        }
    }
})
