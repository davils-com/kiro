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

package com.davils.kiro.ui.transfer.drag

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTransferAction
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.scene.ComposeSceneDragAndDropNode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.transfer.Limits
import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.awt.internal.AwtTransferable
import com.davils.kiro.ui.transfer.content.TransferContent
import com.davils.kiro.ui.transfer.content.TransferKind
import com.davils.kiro.ui.transfer.content.transferContent
import com.davils.kiro.ui.transfer.content.transferKey
import com.davils.kiro.ui.transfer.fixture.FakeTransferable
import com.davils.kiro.ui.transfer.fixture.RecordingStart
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.awt.datatransfer.StringSelection
import java.awt.datatransfer.Transferable

private val Inside: Offset = Offset(x = 5f, y = 5f)

private const val GONE: Long = 200

private const val BRIEF: Long = 40

private const val LEAVES: Int = 5

private val Number = transferKey<Int>("number")

private val ComposeUiTest.root: ComposeSceneDragAndDropNode
    get() = (this as SkikoComposeUiTest).scene.rootDragAndDropNode

private fun eventOf(
    content: Transferable,
    action: DragAndDropTransferAction? = DragAndDropTransferAction.Copy,
): DragAndDropEvent = DragAndDropEvent(action, content, Inside)

private fun ComposeSceneDragAndDropNode.hover(event: DragAndDropEvent): Boolean {
    val isAccepted = acceptDragAndDropTransfer(event)
    if (!isAccepted) return false
    onStarted(event)
    onEntered(event)
    onMoved(event)
    return true
}

private fun ComposeSceneDragAndDropNode.start(): DragAndDropTransferData? {
    val scope = RecordingStart()
    with(scope) { startDragAndDropTransfer(Inside) { data != null } }
    return scope.data
}

class DragAndDropTest : FunSpec({
    context("a drop target") {
        test("shows a content it takes and gets it when it is dropped") {
            val state = DropTargetState()
            val drops = mutableListOf<Drop>()
            runComposeUiTest {
                setContent {
                    val target = Modifier.dropTarget(accepts = accepting(TransferKind.Text), state = state) { drop ->
                        drops.add(drop)
                    }
                    Box(Modifier.size(10.dp).then(target))
                }
                waitForIdle()
                val event = eventOf(StringSelection("text"))

                root.hover(event) shouldBe true
                state.isActive shouldBe true
                state.isOver shouldBe true
                state.kinds shouldBe setOf(TransferKind.Text)
                "$state" shouldBe "DropTargetState(isActive=true, isOver=true)"
                root.onExited(event)
                mainClock.advanceTimeBy(GONE)
                state.isOver shouldBe false
                root.hover(event) shouldBe true
                root.onDrop(event) shouldBe true
                root.onEnded(event)
                state.isActive shouldBe false
                state.isOver shouldBe false
            }
            drops.map { drop -> drop.content.text to drop.action } shouldBe listOf("text" to TransferAction.Copy)
        }

        test("does not flicker when the system reports a leave between two moves") {
            val state = DropTargetState()
            runComposeUiTest {
                setContent {
                    val target = Modifier.dropTarget(
                        accepts = accepting(TransferKind.Text),
                        state = state,
                        onDrop = { true },
                    )
                    Box(Modifier.size(10.dp).then(target))
                }
                waitForIdle()
                mainClock.autoAdvance = false
                val event = eventOf(StringSelection("text"))
                root.hover(event) shouldBe true

                repeat(LEAVES) {
                    root.onExited(event)
                    root.onEnded(event)
                    mainClock.advanceTimeBy(BRIEF)
                    state.isOver shouldBe true
                    root.hover(event) shouldBe true
                }
                mainClock.advanceTimeBy(GONE)
                state.isOver shouldBe true

                root.onExited(event)
                root.onEnded(event)
                mainClock.advanceTimeBy(GONE)
                state.isOver shouldBe false
                state.isActive shouldBe false
            }
        }

        test("stays as it is for anything else and while it is disabled") {
            val state = DropTargetState()
            var isEnabled by mutableStateOf(true)
            runComposeUiTest {
                setContent {
                    val target = Modifier.dropTarget(
                        accepts = accepting(Number),
                        state = state,
                        isEnabled = isEnabled,
                        onDrop = { true },
                    )
                    Box(Modifier.size(10.dp).then(target))
                }
                waitForIdle()
                val number = AwtTransferable.dragged(transferContent { value(Number, 1) })

                root.hover(eventOf(StringSelection("text"))) shouldBe false
                state.isActive shouldBe false
                root.hover(eventOf(number)) shouldBe true
                isEnabled = false
                waitForIdle()
                root.onDrop(eventOf(number)) shouldBe false
                root.hover(eventOf(number)) shouldBe false
            }
        }

        test("refuses an action it does not allow, a content it cannot read and what its owner does not want") {
            val refusals = mutableListOf<TransferRefusal>()
            val drops = mutableListOf<Drop>()
            runComposeUiTest {
                setContent {
                    val target = Modifier.dropTarget(
                        accepts = accepting(TransferKind.Text),
                        state = DropTargetState(),
                        actions = setOf(TransferAction.Copy),
                        onRefuse = refusals::add,
                        onDrop = { drop ->
                            drops += drop
                            false
                        },
                    )
                    Box(Modifier.size(10.dp).then(target))
                }
                waitForIdle()
                val text = StringSelection("text")
                val large = StringSelection("a".repeat(Limits.MAX_TEXT_LENGTH + 1))

                root.hover(eventOf(text)) shouldBe true
                root.onDrop(eventOf(text, DragAndDropTransferAction.Move)) shouldBe false
                root.hover(eventOf(text)) shouldBe true
                root.onDrop(eventOf(text, null)) shouldBe false
                drops.size shouldBe 0
                root.hover(eventOf(large)) shouldBe true
                root.onDrop(eventOf(large)) shouldBe false
                refusals shouldBe listOf(TransferRefusal.TooLarge)
                root.hover(eventOf(text)) shouldBe true
                root.onDrop(eventOf(FakeTransferable(emptyMap()))) shouldBe false
                refusals shouldBe listOf(TransferRefusal.TooLarge, TransferRefusal.Unreadable)
                root.hover(eventOf(text)) shouldBe true
                root.onDrop(eventOf(text)) shouldBe false
                drops.size shouldBe 1
            }
        }

        test("forgets the content when it leaves the composition or gets another state") {
            val first = DropTargetState()
            val second = DropTargetState()
            var state by mutableStateOf(first)
            var isShown by mutableStateOf(true)
            runComposeUiTest {
                setContent {
                    if (isShown) {
                        val target = Modifier.dropTarget(
                            accepts = accepting(TransferKind.Text),
                            state = state,
                            onDrop = { true },
                        )
                        Box(Modifier.size(10.dp).then(target))
                    }
                }
                waitForIdle()
                val event = eventOf(StringSelection("text"))

                root.hover(event) shouldBe true
                state = second
                waitForIdle()
                first.isActive shouldBe false
                root.hover(event) shouldBe true
                second.isActive shouldBe true
                isShown = false
                waitForIdle()
                second.isActive shouldBe false
            }
        }
    }

    context("a drag source") {
        test("hands out its content with its actions and learns what became of it") {
            val results = mutableListOf<TransferAction?>()
            var content: TransferContent? by mutableStateOf(transferContent { value(Number, 7) })
            runComposeUiTest {
                setContent {
                    val source = Modifier.dragSource(
                        content = { content },
                        actions = setOf(TransferAction.Move, TransferAction.Copy),
                        onFinish = results::add,
                    )
                    Box(Modifier.size(10.dp).then(source))
                }
                waitForIdle()

                val data = checkNotNull(root.start())
                data.supportedActions.toList() shouldBe
                    listOf(DragAndDropTransferAction.Move, DragAndDropTransferAction.Copy)
                data.dragDecorationOffset shouldBe Inside
                val finish = checkNotNull(data.onTransferCompleted)
                finish(DragAndDropTransferAction.Move)
                finish(null)
                content = null
                waitForIdle()
                root.start() shouldBe null
            }
            results shouldBe listOf(TransferAction.Move, null)
        }

        test("draws the decoration it is given and needs an action") {
            runComposeUiTest {
                setContent {
                    val source = Modifier.dragSource(
                        content = { transferContent { text("text") } },
                        decoration = {},
                    )
                    Box(Modifier.size(10.dp).then(source))
                }
                waitForIdle()
                root.start() shouldNotBe null
            }
            shouldThrow<IllegalArgumentException> { Modifier.dragSource(content = { null }, actions = emptySet()) }
        }
    }

    context("the values of a drag") {
        test("show no content and are equal by what they say") {
            val filter = accepting(TransferKind.Text)
            filter shouldBe DropFilter(kinds = setOf(TransferKind.Text))
            filter.hashCode() shouldBe accepting(TransferKind.Text).hashCode()
            filter shouldNotBe accepting(Number)
            "${accepting(Number)}" shouldBe "DropFilter(kinds=[], keys=[TransferKey(number)])"
            val content = transferContent { text("s3cr3t") }
            val drop = Drop(content = content, action = TransferAction.Link)
            drop shouldBe Drop(content = content, action = TransferAction.Link)
            drop.hashCode() shouldBe Drop(content = content, action = TransferAction.Link).hashCode()
            "$drop" shouldBe "Drop(TransferContent(kinds=[Text], links=0, files=0), Link)"
        }
    }
})
