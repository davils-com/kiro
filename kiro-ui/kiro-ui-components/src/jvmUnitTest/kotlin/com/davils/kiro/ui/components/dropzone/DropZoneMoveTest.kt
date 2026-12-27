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
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferAction
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.components.fixture.TAG
import com.davils.kiro.ui.components.fixture.Themed
import com.davils.kiro.ui.components.fixture.reducedMotion
import com.davils.kiro.ui.transfer.clipboard.LocalTransferClipboard
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.drag.accepting
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.awt.datatransfer.StringSelection

class DropZoneMoveTest : FunSpec({
    context("a content that its source offers to move") {
        test("is taken without telling the source that it was moved") {
            val taken = mutableListOf<String?>()
            runComposeUiTest {
                setContent {
                    Themed(reducedMotion) {
                        CompositionLocalProvider(LocalTransferClipboard provides TransferClipboardMock()) {
                            DropZone(
                                accepts = accepting(TransferKind.Text),
                                onTransfer = { content -> taken.add(content.text) },
                                modifier = Modifier.testTag(TAG),
                            )
                        }
                    }
                }
                waitForIdle()
                val place = onNodeWithTag(TAG).fetchSemanticsNode().boundsInRoot.center
                val event = DragAndDropEvent(DragAndDropTransferAction.Move, StringSelection("text"), place)
                val root = (this as SkikoComposeUiTest).scene.rootDragAndDropNode

                root.acceptDragAndDropTransfer(event) shouldBe true
                root.onStarted(event)
                root.onEntered(event)
                root.onMoved(event)
                root.onDrop(event) shouldBe false
            }

            taken shouldBe listOf("text")
        }
    }
})
