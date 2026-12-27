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

package com.davils.kiro.ui.data.kanban

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.style.Border
import com.davils.kiro.ui.data.fixture.TAG
import com.davils.kiro.ui.data.fixture.Themed
import com.davils.kiro.ui.data.fixture.announcing
import com.davils.kiro.ui.data.fixture.formatsOf
import com.davils.kiro.ui.data.fixture.runLoggingComposeUiTest
import com.davils.kiro.ui.data.fixture.runRecordingComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith

private const val TODO: String = "todo"
private const val DOING: String = "doing"
private const val DONE: String = "done"
private const val TODO_TITLE: String = "To do"
private const val PLAN: String = "Plan the release"
private const val WRITE: String = "Write the notes"
private const val TEST: String = "Test the build"
private const val SHIP: String = "Ship it"
private const val IDEAS: String = "Ideas"
private const val FIRST: String = "To do, position 1 of 2"
private const val SECOND: String = "To do, position 2 of 2"
private const val DOING_FIRST: String = "Doing, position 1 of 1"
private const val LANE: Float = 260f
private const val SLOP: Float = 30f
private const val STEPS: Int = 10

private val start: List<KanbanColumn> = listOf(
    KanbanColumn(
        id = TODO,
        title = TODO_TITLE,
        cards = listOf(
            KanbanCard(id = PLAN, title = PLAN, description = "Pick a date"),
            KanbanCard(id = WRITE, title = WRITE),
        ),
    ),
    KanbanColumn(id = DOING, title = "Doing", cards = listOf(KanbanCard(id = TEST, title = TEST))),
    KanbanColumn(id = DONE, title = "Done", cards = emptyList()),
)

private fun ids(columns: List<KanbanColumn>): List<List<String>> =
    columns.map { column -> column.cards.map(KanbanCard::id) }

@OptIn(ExperimentalTestApi::class)
class KanbanTest : FunSpec({
    val light = Theme.light()
    val styles = KanbanStyles.Default

    context("styles") {
        test("derive the columns, the cards and the line where a card lands from the tokens") {
            val style = styles.resolve(light)
            val colors = light.colors

            style.gap shouldBe light.spacing(steps = 3f)
            style.columnWidth shouldBe light.spacing(steps = 72f)
            style.columnPadding shouldBe light.spacing(steps = 2f)
            style.cardPadding shouldBe light.spacing(steps = 3f)
            style.columnShape shouldBe light.radii.shape(light.radii.lg)
            style.cardShape shouldBe light.radii.shape(light.radii.md)
            style.columnContainer shouldBe colors.surface.sunken
            style.columnBorder shouldBe Border(width = light.borders.thin, color = colors.stroke.hairline)
            style.cardColors.container.default shouldBe colors.surface.raised
            style.cardColors.border.hovered shouldBe colors.stroke.strong
            style.pickedBorder shouldBe Border(width = light.borders.thick, color = colors.accent.solid)
            style.markerColor shouldBe colors.accent.solid
            style.titleStyle.fontSize shouldBe light.typography.scale.sm.fontSize
            style.descriptionStyle.fontSize shouldBe light.typography.scale.xs.fontSize
            style.hashCode() shouldBe styles.resolve(light).hashCode()
        }

        test("say the places and the moves in the language of the theme") {
            val german = styles.resolve(light.copy(formats = formatsOf("de")))

            german.emptyText shouldBe "Keine Karten"
            german.countText(2) shouldBe "Karten: 2"
            german.positionText("Erledigt", 1, 2) shouldBe "Erledigt, Position 1 von 2"
            german.cancelledText(SHIP, "Offen") shouldBe "Verschieben abgebrochen. $SHIP bleibt in Offen."
            styles.resolve(light).droppedText(SHIP, "Done", 2, 2) shouldBe "Dropped $SHIP. Done, position 2 of 2."
        }
    }

    context("the board") {
        test("shows the columns with their titles, their numbers of cards and a text in an empty column") {
            runComposeUiTest {
                setContent { Themed { Kanban(columns = start, onMove = {}) } }

                onNodeWithText(TODO_TITLE).assertExists()
                onNodeWithText("Pick a date").assertExists()
                onNodeWithText("No cards").assertExists()
                val count = onNodeWithText("2").fetchSemanticsNode().config
                count.getOrNull(SemanticsProperties.ContentDescription) shouldBe listOf("Cards: 2")
            }
        }

        test("tells a screen reader the place of each card and opens a card on a click") {
            val opened = runLoggingComposeUiTest<String> { log ->
                setContent { Themed { Kanban(columns = start, onMove = {}, onOpen = { card -> log(card.id) }) } }

                onNodeWithText(WRITE, useUnmergedTree = true).assertExists()
                onNode(hasStateDescription(SECOND)).assertExists()
                onNode(hasStateDescription(SECOND)).performClick()
            }

            opened shouldBe listOf(WRITE)
        }
    }

    context("a finger") {
        test("that scrolls takes no card along, and one that rests on a card first does") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                setContent { Themed { Kanban(columns = start, onMove = log) } }

                val card = onNode(hasStateDescription(FIRST))
                card.performTouchInput {
                    down(center)
                    repeat(STEPS) { moveBy(Offset(x = LANE / STEPS, y = 0f)) }
                    up()
                }
                waitForIdle()
                card.performTouchInput {
                    down(center)
                    advanceEventTime(viewConfiguration.longPressTimeoutMillis * 2)
                    repeat(STEPS) { moveBy(Offset(x = LANE / STEPS, y = 0f)) }
                    up()
                }
            }

            moves.map { move -> move.cardId } shouldBe listOf(PLAN)
        }
    }

    context("a click on a card") {
        test("takes the focus before it opens the card") {
            val typing = mutableListOf<Boolean>()
            val seen = runLoggingComposeUiTest<Boolean> { log ->
                val requester = FocusRequester()
                setContent {
                    Themed {
                        Column {
                            val watching = Modifier.onFocusChanged { focus -> typing += focus.isFocused }
                            val field = Modifier.focusRequester(requester).size(10.dp).focusable()
                            Box(modifier = watching.then(field))
                            Kanban(columns = start, onMove = {}, onOpen = { log(typing.last()) })
                        }
                    }
                }
                runOnIdle { requester.requestFocus() }
                typing.last() shouldBe true
                onNode(hasStateDescription(SECOND)).performMouseInput { click() }
            }

            seen shouldBe listOf(false)
        }
    }

    context("the keys") {
        test("walk from card to card and open the focused card with Enter") {
            val opened = runLoggingComposeUiTest<String> { log ->
                setContent { Themed { Kanban(columns = start, onMove = {}, onOpen = { card -> log(card.id) }) } }

                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onNode(hasStateDescription(SECOND)).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onNode(hasStateDescription(DOING_FIRST)).assertIsFocused()
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                onRoot().performKeyInput { pressKey(Key.MoveEnd) }
                onRoot().performKeyInput { pressKey(Key.Enter) }
            }

            opened shouldBe listOf(WRITE)
        }

        test("pick up a card with the space bar, move it with the arrows and drop it, and announce each step") {
            announcing(
                content = {
                    var columns by remember { mutableStateOf(start) }
                    Kanban(columns = columns, onMove = { move -> columns = move.applyTo(columns) })
                },
            ) { announcer ->
                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                waitForIdle()
                announcer.announcements.first().first shouldStartWith "Picked up $PLAN. To do, position 1 of 2."
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                announcer.announcements.map { (text, _) -> text } shouldContain "Doing, position 1 of 2"
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                waitForIdle()
                announcer.announcements.map { (text, _) -> text } shouldContain
                    "Dropped $PLAN. Doing, position 2 of 2."
                onNode(hasStateDescription("Doing, position 2 of 2")).assertIsFocused()
            }
        }

        test("leave the keys to an element in the card that has the focus") {
            val opened = runLoggingComposeUiTest<String> { log ->
                setContent {
                    Themed {
                        Kanban(columns = start, onMove = {}, onOpen = { card -> log(card.title) }) { card ->
                            val field = Modifier.testTag(card.title).size(8.dp).onKeyEvent { true }
                            Box(modifier = field.focusable())
                        }
                    }
                }

                val field = onNodeWithTag(PLAN, useUnmergedTree = true)
                field.requestFocus()
                field.performKeyInput { pressKey(Key.Enter) }
            }

            opened.shouldBeEmpty()
        }

        test("put a picked card back where it was on Escape or when the focus leaves, and drop it in place") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                setContent { Themed { Kanban(columns = start, onMove = log) } }

                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { pressKey(Key.Escape) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onRoot().performKeyInput { pressKey(Key.Tab) }
            }

            moves.shouldBeEmpty()
        }

        test("drop a picked card where it can still go when the board changes meanwhile") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                var columns by mutableStateOf(start)
                setContent { Themed { Kanban(columns = columns, onMove = log) } }

                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                columns = start.take(1)
                waitForIdle()
                onRoot().performKeyInput { pressKey(Key.DirectionDown) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
            }

            moves shouldBe listOf(KanbanMove(cardId = PLAN, fromColumn = TODO, toColumn = TODO, toIndex = 1))
        }

        test("drop a picked card in the column that was announced when a column comes before it") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                var columns by mutableStateOf(start)
                setContent { Themed { Kanban(columns = columns, onMove = log) } }

                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                columns = listOf(KanbanColumn(id = IDEAS, title = IDEAS, cards = emptyList())) + start
                waitForIdle()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
            }

            moves shouldBe listOf(KanbanMove(cardId = PLAN, fromColumn = TODO, toColumn = DOING, toIndex = 0))
        }

        test("drop a picked card in the column that was announced when a column before it goes") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                var columns by mutableStateOf(start)
                setContent { Themed { Kanban(columns = columns, onMove = log) } }

                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                columns = start.drop(1)
                waitForIdle()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
            }

            moves shouldBe listOf(KanbanMove(cardId = TEST, fromColumn = DOING, toColumn = DONE, toIndex = 0))
        }

        test("leave a picked card where it is, and say so, when the column that was announced goes") {
            var columns by mutableStateOf(start)
            val moves = mutableListOf<KanbanMove>()
            announcing(content = { Kanban(columns = columns, onMove = { move -> moves += move }) }) { announcer ->
                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                waitForIdle()
                columns = start.take(2)
                waitForIdle()
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                waitForIdle()

                announcer.announcements.last().first shouldBe styles.resolve(light).cancelledText(PLAN, TODO_TITLE)
            }
            moves.shouldBeEmpty()
        }

        test("move a card to the end of another column, mirrored in a language read from right to left") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                setContent {
                    Themed {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Kanban(columns = start, onMove = log)
                        }
                    }
                }

                onNode(hasStateDescription(FIRST)).requestFocus()
                onRoot().performKeyInput { pressKey(Key.DirectionLeft) }
                onRoot().performKeyInput { pressKey(Key.Spacebar) }
                onRoot().performKeyInput { pressKey(Key.DirectionRight) }
                onRoot().performKeyInput { pressKey(Key.MoveEnd) }
                onRoot().performKeyInput { pressKey(Key.Enter) }
            }

            moves shouldBe listOf(KanbanMove(cardId = TEST, fromColumn = DOING, toColumn = TODO, toIndex = 2))
        }
    }

    context("a screen reader") {
        test("offers only the moves a card can make and moves it at once") {
            val board = runRecordingComposeUiTest(initial = start) { record ->
                setContent {
                    Themed {
                        var columns by remember { mutableStateOf(start) }
                        Kanban(
                            columns = columns,
                            onMove = { move ->
                                columns = move.applyTo(columns)
                                record(columns)
                            },
                        )
                    }
                }

                val card = onNode(hasStateDescription(DOING_FIRST))
                val config = card.fetchSemanticsNode().config
                val actions = config.getOrNull(SemanticsActions.CustomActions).orEmpty()
                actions.map { action -> action.label } shouldBe
                    listOf("Move to the previous column", "Move to the next column")
                actions.last().action() shouldBe true
                waitForIdle()
            }

            ids(board) shouldBe listOf(listOf(PLAN, WRITE), emptyList(), listOf(TEST))
        }
    }

    context("the pointer") {
        test("goes on with a drag when the style changes meanwhile") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                var empty by mutableStateOf("Nothing")
                setContent {
                    Themed {
                        Kanban(
                            columns = start,
                            onMove = log,
                            modifier = Modifier.width(900.dp),
                            style = kanbanStyle().copy(emptyText = empty),
                        )
                    }
                }

                onNode(hasStateDescription(SECOND)).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = 0f, y = SLOP))
                    moveBy(Offset(x = LANE / 2, y = 0f))
                }
                empty = "Empty"
                waitForIdle()
                onNode(hasStateDescription(SECOND)).performMouseInput {
                    moveBy(Offset(x = LANE / 2, y = -LANE / 2))
                    release()
                }
            }

            moves shouldBe listOf(KanbanMove(cardId = WRITE, fromColumn = TODO, toColumn = DOING, toIndex = 0))
        }

        test("shows a card at its place again when it goes and comes back during a drag") {
            runComposeUiTest {
                var columns by mutableStateOf(start)
                setContent { Themed { Kanban(columns = columns, onMove = {}, modifier = Modifier.width(900.dp)) } }
                val before = onNode(hasStateDescription(SECOND)).getBoundsInRoot()

                onNode(hasStateDescription(SECOND)).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = 0f, y = SLOP))
                    moveBy(Offset(x = LANE / 2, y = 0f))
                }
                columns = start.drop(1)
                waitForIdle()
                columns = start
                waitForIdle()

                onNode(hasStateDescription(SECOND)).getBoundsInRoot() shouldBe before
            }
        }

        test("drags a card into another column and drops it between the cards there") {
            val moves = runLoggingComposeUiTest<KanbanMove> { log ->
                setContent {
                    Themed { Kanban(columns = start, onMove = log, modifier = Modifier.testTag(TAG).width(900.dp)) }
                }

                onNode(hasStateDescription(SECOND)).performMouseInput {
                    moveTo(center)
                    press()
                    moveBy(Offset(x = 0f, y = SLOP))
                    moveBy(Offset(x = LANE / 2, y = 0f))
                    moveBy(Offset(x = LANE / 2, y = -LANE / 2))
                    release()
                }
            }

            moves shouldBe listOf(KanbanMove(cardId = WRITE, fromColumn = TODO, toColumn = DOING, toIndex = 0))
        }
    }
})
