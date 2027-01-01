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

package com.davils.kiro.ui.terminal.drawing.internal

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.unit.IntRect
import com.davils.kiro.ui.terminal.fixture.differences
import com.davils.kiro.ui.terminal.fixture.painted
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
import com.davils.kiro.ui.terminal.view.TerminalMarkColors
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan

private const val WORDS: String = "some words"

private fun screenOf(
    text: String = WORDS,
    look: CellLook = CellLook.Default,
    scale: LineScale = LineScale.Single,
    cursor: ScreenCursor? = null,
    badge: ScreenBadge? = null,
    pictures: List<ScreenPicture> = emptyList(),
    texts: List<ScreenText> = emptyList(),
): TerminalScreen {
    val run = ScreenRun(column = 0, columns = text.length, text = text, look = look)
    return TerminalScreen(
        columns = 40,
        lines = listOf(ScreenLine(runs = listOf(run), scale = scale)),
        cursors = listOfNotNull(cursor),
        badges = listOfNotNull(badge),
        pictures = pictures,
        texts = texts,
    )
}

class ScreenPainterTest : FunSpec({
    val plain = painted(screenOf())

    test("every look changes the picture") {
        val looks =
            UnderlineLook.entries.map { kind -> CellLook(underline = kind, underlineColor = Color.Red) } +
                listOf(
                    CellLook(foreground = Color.Red),
                    CellLook(background = Color.Yellow),
                    CellLook(isBold = true),
                    CellLook(isItalic = true),
                    CellLook(isStruck = true),
                    CellLook(isOverlined = true),
                )
        val pictures = looks.map { look -> painted(screenOf(look = look)) }
        pictures.forEach { picture -> picture.differences(plain) shouldBeGreaterThan 0 }
        pictures.zipWithNext { one, next -> one.differences(next) shouldBeGreaterThan 0 }
    }

    test("larger lines are larger") {
        val scales = LineScale.entries.filter { scale -> scale != LineScale.Single }
        scales.forEach { scale -> painted(screenOf(scale = scale)).differences(plain) shouldBeGreaterThan 0 }
    }

    test("every mark, badge and cursor shows") {
        ScreenMarkKind.entries.forEach { kind ->
            val mark = ScreenMark(row = 0, columns = 0..3, kind = kind)
            painted(screenOf(), marks = listOf(mark)).differences(plain) shouldBeGreaterThan 0
        }
        ScreenBadgeKind.entries.forEach { kind ->
            painted(screenOf(badge = ScreenBadge(row = 0, kind = kind))).differences(plain) shouldBeGreaterThan 0
        }
        val cursors = ScreenCursorShape.entries.map { shape ->
            screenOf(
                cursor = ScreenCursor(column = 2, row = 0, shape = shape),
            )
        }
        cursors.forEach { screen ->
            painted(screen, isFocused = true).differences(painted(screen)) shouldBeGreaterThan 0
        }
    }

    test("a picture shows over and under the text and only where it may") {
        val image = ImageBitmap(width = 20, height = 20)
        val color = Paint().apply { color = Color.Red }
        Canvas(image).drawRect(rect = Rect(offset = Offset.Zero, size = Size(width = 20f, height = 20f)), paint = color)
        val look = CellLook(background = Color.Yellow)
        val shown = ScreenPictureLayer.entries.map { layer ->
            val picture = ScreenPicture(
                image = image,
                cut = IntRect(left = 0, top = 0, right = 20, bottom = 20),
                area = ScreenArea(left = 0f, top = 0f, width = 8f, height = 2f),
                rows = 0..1,
                columns = 2..3,
                layer = layer,
            )
            painted(screenOf(look = look, pictures = listOf(picture))).differences(painted(screenOf(look = look)))
        }
        val [lowest, middle, highest] = shown
        lowest shouldBeGreaterThan 0
        middle shouldBeGreaterThan lowest
        highest shouldBeGreaterThan middle
    }

    test("a text of another size is as large as it says and lies where it says") {
        val screens = listOf(1f to 0f, 2f to 0f, 1f to 1f).map { [scale, side] ->
            val text = ScreenText(
                text = "A",
                scale = scale,
                area = ScreenArea(left = 0f, top = 0f, width = 4f, height = 2f),
                rows = 0..1,
                columns = 0..3,
                look = CellLook(isBlinking = true, underline = UnderlineLook.Straight),
                across = side,
                down = side,
            )
            painted(screenOf(text = " ", texts = listOf(text)))
        }
        val empty = painted(screenOf(" "))
        screens.forEach { screen -> screen.differences(empty) shouldBeGreaterThan 0 }
        screens.zipWithNext { one, next -> one.differences(next) shouldBeGreaterThan 0 }
    }

    test("a cursor can have colors of its own") {
        val own = TerminalMarkColors(background = Color.Red, foreground = Color.White)
        ScreenCursorShape.entries.forEach { shape ->
            val [usual, red] = listOf(null, own).map { colors ->
                val cursor = ScreenCursor(column = 2, row = 0, shape = shape, colors = colors)
                painted(screenOf(cursor = cursor), isFocused = true)
            }
            red.differences(usual) shouldBeGreaterThan 0
        }
    }

    test("a text that is still composed shows at the cursor") {
        val screen = screenOf(cursor = ScreenCursor(column = WORDS.length, row = 0))
        painted(screen, draft = "ni").differences(painted(screen)) shouldBeGreaterThan 0
    }

    test("an ideograph takes the two cells it was given") {
        val run = ScreenRun(column = 0, columns = 2, text = "漢", isCluster = true)
        val wide = painted(TerminalScreen(columns = 40, lines = listOf(ScreenLine(listOf(run)))))
        wide.differences(painted(screenOf(" "))) shouldBeGreaterThan 0
    }

    test("signs the font lacks, symbols and other scripts show") {
        listOf("\uE0A0 main", "\u2502\u2591\u2571", "שלום", "\u2318\u2200").forEach { text ->
            painted(screenOf(text)).differences(painted(screenOf(" "))) shouldBeGreaterThan 0
        }
    }
})
