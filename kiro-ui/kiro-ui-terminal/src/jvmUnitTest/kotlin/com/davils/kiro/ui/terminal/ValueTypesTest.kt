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

package com.davils.kiro.ui.terminal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.PointerKeyboardModifiers
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.terminal.fixture.ValueSample
import com.davils.kiro.ui.terminal.input.TerminalGrid
import com.davils.kiro.ui.terminal.input.TerminalPointer
import com.davils.kiro.ui.terminal.input.TerminalPointerKind
import com.davils.kiro.ui.terminal.screen.CellLook
import com.davils.kiro.ui.terminal.screen.LineScale
import com.davils.kiro.ui.terminal.screen.ScreenArea
import com.davils.kiro.ui.terminal.screen.ScreenBadge
import com.davils.kiro.ui.terminal.screen.ScreenBadgeKind
import com.davils.kiro.ui.terminal.screen.ScreenCursor
import com.davils.kiro.ui.terminal.screen.ScreenCursorShape
import com.davils.kiro.ui.terminal.screen.ScreenLine
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import com.davils.kiro.ui.terminal.screen.ScreenPicture
import com.davils.kiro.ui.terminal.screen.ScreenPictureLayer
import com.davils.kiro.ui.terminal.screen.ScreenRun
import com.davils.kiro.ui.terminal.screen.ScreenText
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.screen.UnderlineLook
import com.davils.kiro.ui.terminal.view.TerminalBadgeColors
import com.davils.kiro.ui.terminal.view.TerminalMarkColors
import com.davils.kiro.ui.terminal.view.TerminalViewStyles
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.string.shouldStartWith

private const val SECRET: String = "hunter2"

private const val BEHIND: Int = 8

private val red = CellLook(foreground = Color.Red)

private val looks = listOf(
    CellLook(),
    CellLook(),
    red,
    CellLook(background = Color.Red),
    CellLook(isBold = true),
    CellLook(isItalic = true),
    CellLook(isBlinking = true),
    CellLook(isStruck = true),
    CellLook(isOverlined = true),
    CellLook(underline = UnderlineLook.Curly),
    CellLook(underlineColor = Color.Red),
)

private val runs = listOf(
    ScreenRun(column = 0, columns = 1, text = "a"),
    ScreenRun(column = 0, columns = 1, text = "a"),
    ScreenRun(column = 1, columns = 1, text = "a"),
    ScreenRun(column = 0, columns = 2, text = "ab"),
    ScreenRun(column = 0, columns = 1, text = "b"),
    ScreenRun(column = 0, columns = 1, text = "a", look = red),
    ScreenRun(column = 0, columns = 1, text = "a", isCluster = true),
)

private val cursors = listOf(
    ScreenCursor(column = 0, row = 0),
    ScreenCursor(column = 0, row = 0),
    ScreenCursor(column = 1, row = 0),
    ScreenCursor(column = 0, row = 1),
    ScreenCursor(column = 0, row = 0, shape = ScreenCursorShape.Bar),
    ScreenCursor(column = 0, row = 0, columns = 2),
    ScreenCursor(column = 0, row = 0, isBlinking = true),
    ScreenCursor(column = 0, row = 0, colors = TerminalMarkColors(background = Color.Red, foreground = Color.White)),
)

private val area = ScreenArea(left = 0f, top = 0f, width = 2f, height = 1f)

private val areas = listOf(
    area,
    ScreenArea(left = 0f, top = 0f, width = 2f, height = 1f),
    ScreenArea(left = 1f, top = 0f, width = 2f, height = 1f),
    ScreenArea(left = 0f, top = 1f, width = 2f, height = 1f),
    ScreenArea(left = 0f, top = 0f, width = 1f, height = 1f),
    ScreenArea(left = 0f, top = 0f, width = 2f, height = 2f),
)

private val image = ImageBitmap(width = 4, height = 4)

private val cut = IntRect(left = 0, top = 0, right = 4, bottom = 4)

private val moved = cut.translate(IntOffset(x = 1, y = 0))

private val pictures = listOf(
    ScreenPicture(image = image, cut = cut, area = area, rows = 0..0, columns = 0..1),
    ScreenPicture(image = image, cut = cut, area = area, rows = 0..0, columns = 0..1),
    ScreenPicture(image = ImageBitmap(width = 4, height = 4), cut = cut, area = area, rows = 0..0, columns = 0..1),
    ScreenPicture(image = image, cut = moved, area = area, rows = 0..0, columns = 0..1),
    ScreenPicture(image = image, cut = cut, area = areas.last(), rows = 0..0, columns = 0..1),
    ScreenPicture(image = image, cut = cut, area = area, rows = 1..1, columns = 0..1),
    ScreenPicture(image = image, cut = cut, area = area, rows = 0..0, columns = 0..0),
    ScreenPicture(
        image = image,
        cut = cut,
        area = area,
        rows = 0..0,
        columns = 0..1,
        layer = ScreenPictureLayer.BelowText,
    ),
)

private val texts = listOf(
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 0..0, columns = 0..1),
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 0..0, columns = 0..1),
    ScreenText(text = "a", scale = 2f, area = area, rows = 0..0, columns = 0..1),
    ScreenText(text = SECRET, scale = 1f, area = area, rows = 0..0, columns = 0..1),
    ScreenText(text = SECRET, scale = 2f, area = areas.last(), rows = 0..0, columns = 0..1),
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 1..1, columns = 0..1),
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 0..0, columns = 0..0),
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 0..0, columns = 0..1, look = red),
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 0..0, columns = 0..1, across = 1f),
    ScreenText(text = SECRET, scale = 2f, area = area, rows = 0..0, columns = 0..1, down = 1f),
)

private val marks = listOf(
    ScreenMark(row = 0, columns = 0..1, kind = ScreenMarkKind.Match),
    ScreenMark(row = 0, columns = 0..1, kind = ScreenMarkKind.Match),
    ScreenMark(row = 1, columns = 0..1, kind = ScreenMarkKind.Match),
    ScreenMark(row = 0, columns = 0..2, kind = ScreenMarkKind.Match),
    ScreenMark(row = 0, columns = 0..1, kind = ScreenMarkKind.Link),
)

private val grids = listOf(
    TerminalGrid(columns = 80, rows = 24, cellWidth = 8, cellHeight = 16),
    TerminalGrid(columns = 80, rows = 24, cellWidth = 8, cellHeight = 16),
    TerminalGrid(columns = 81, rows = 24, cellWidth = 8, cellHeight = 16),
    TerminalGrid(columns = 80, rows = 25, cellWidth = 8, cellHeight = 16),
    TerminalGrid(columns = 80, rows = 24, cellWidth = 9, cellHeight = 16),
    TerminalGrid(columns = 80, rows = 24, cellWidth = 8, cellHeight = 17),
)

private fun badgeColorsOf(
    open: Color = Color.Gray,
    success: Color = Color.Green,
    failure: Color = Color.Red,
    bookmark: Color = Color.Cyan,
): TerminalBadgeColors = TerminalBadgeColors(open = open, success = success, failure = failure, bookmark = bookmark)

private val badgeColors = listOf(
    badgeColorsOf(),
    badgeColorsOf(),
    badgeColorsOf(open = Color.Blue),
    badgeColorsOf(success = Color.Blue),
    badgeColorsOf(failure = Color.Blue),
    badgeColorsOf(bookmark = Color.Blue),
)

private val markColors = listOf(
    TerminalMarkColors(background = Color.Red, foreground = Color.White),
    TerminalMarkColors(background = Color.Red, foreground = Color.White),
    TerminalMarkColors(background = Color.Blue, foreground = Color.White),
    TerminalMarkColors(background = Color.Red, foreground = Color.Black),
)

private val style = TerminalViewStyles.Default.resolve(Theme.light())

private val styles = listOf(
    style,
    style.copy(),
    style.copy(colors = TerminalViewStyles.Default.resolve(Theme.dark()).colors),
    style.copy(match = markColors.first()),
    style.copy(currentMatch = markColors.first()),
    style.copy(badges = badgeColors.last()),
    style.copy(text = style.text.copy(color = Color.Red)),
    style.copy(lineHeight = 2f),
    style.copy(hasLigatures = !style.hasLigatures),
    style.copy(cursorWidth = 7.dp),
    style.copy(padding = 7.dp),
    style.copy(scroll = style.scroll.copy(thickness = 99.dp)),
)

private val samples = listOf(
    ValueSample(name = "CellLook", values = looks),
    ValueSample(name = "ScreenRun", values = runs),
    ValueSample(
        name = "ScreenLine",
        values = listOf(
            ScreenLine(runs.take(1)),
            ScreenLine(runs.take(1)),
            ScreenLine.Empty,
            ScreenLine(runs = runs.take(1), scale = LineScale.Wide),
        ),
    ),
    ValueSample(name = "ScreenCursor", values = cursors),
    ValueSample(name = "ScreenArea", values = areas),
    ValueSample(name = "ScreenPicture", values = pictures),
    ValueSample(name = "ScreenText", values = texts),
    ValueSample(name = "ScreenMark", values = marks),
    ValueSample(
        name = "ScreenBadge",
        values = listOf(
            ScreenBadge(row = 0, kind = ScreenBadgeKind.Open),
            ScreenBadge(row = 0, kind = ScreenBadgeKind.Open),
            ScreenBadge(row = 1, kind = ScreenBadgeKind.Open),
            ScreenBadge(row = 0, kind = ScreenBadgeKind.Failure),
        ),
    ),
    ValueSample(name = "TerminalGrid", values = grids),
    ValueSample(name = "TerminalBadgeColors", values = badgeColors),
    ValueSample(name = "TerminalMarkColors", values = markColors),
    ValueSample(name = "TerminalViewStyle", values = styles),
)

class ValueTypesTest : FunSpec({
    samples.forEach { sample ->
        test("${sample.name} equals its copy and differs from every one with a changed value") {
            sample.copy shouldBe sample.value
            sample.copy.hashCode() shouldBe sample.value.hashCode()
            sample.changed.forEach { changed -> changed shouldNotBe sample.value }
            sample.value shouldNotBe Any()
        }

        test("${sample.name} describes itself by its name") {
            sample.changed.forEach { changed -> changed.toString() shouldStartWith sample.name }
        }
    }

    test("what a terminal shows is not in the description of a screen") {
        val run = ScreenRun(column = 0, columns = SECRET.length, text = SECRET)
        val screen = TerminalScreen(columns = 80, lines = listOf(ScreenLine(listOf(run))))
        listOf(run, screen.lines.first(), screen).forEach { value -> value.toString() shouldNotContain SECRET }
    }

    test("a pointer tells its place and its button") {
        val pointer = TerminalPointer(
            kind = TerminalPointerKind.Move,
            column = 1,
            row = 2,
            position = Offset.Zero,
            isSecondHalf = false,
            button = null,
            clicks = 1,
            modifiers = PointerKeyboardModifiers(),
        )
        pointer.toString() shouldBe "TerminalPointer(kind=Move, column=1, row=2, button=null, clicks=1)"
    }

    test("a run without a character for each cell and a line without a height are refused") {
        shouldThrow<IllegalArgumentException> { ScreenRun(column = 0, columns = 2, text = "a") }
        shouldThrow<IllegalArgumentException> { style.copy(lineHeight = 0f) }
    }

    test("the text of a screen keeps the gaps and leaves out the empty end") {
        val line = ScreenLine(
            listOf(
                ScreenRun(column = 1, columns = 1, text = "a"),
                ScreenRun(column = 4, columns = 3, text = "b  "),
            ),
        )
        val screen = TerminalScreen(columns = 8, lines = listOf(ScreenLine.Empty, line, ScreenLine.Empty))
        screen.text shouldBe "\n a  b"
    }

    test("the text of a screen has the texts of another size where they start") {
        val [first, second] = listOf("big" to 2, "er" to BEHIND).map { [text, column] ->
            val place = ScreenArea(left = column.toFloat(), top = 1f, width = 4f, height = 2f)
            ScreenText(text = text, scale = 2f, area = place, rows = 1..2, columns = column..column + 3)
        }
        val line = ScreenLine(listOf(ScreenRun(column = 0, columns = 1, text = "a")))
        val lines = listOf(ScreenLine.Empty, line, ScreenLine.Empty)
        TerminalScreen(columns = 12, lines = lines, texts = listOf(first, second)).text shouldBe "\na big   er"
    }

    test("an area without a size and a text without one or outside its area are refused") {
        shouldThrow<IllegalArgumentException> { ScreenArea(left = 0f, top = 0f, width = 0f, height = 1f) }
        shouldThrow<IllegalArgumentException> {
            ScreenText(text = "a", scale = 0f, area = area, rows = 0..0, columns = 0..0)
        }
        shouldThrow<IllegalArgumentException> {
            ScreenText(text = "a", scale = 1f, area = area, rows = 0..0, columns = 0..0, down = 2f)
        }
    }
})
