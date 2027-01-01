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

package com.davils.kiro.platform.terminal.machine.internal

import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.TerminalSize
import com.davils.kiro.platform.terminal.cell.LineSize
import com.davils.kiro.platform.terminal.cell.internal.Row
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.color.internal.ColorTable
import com.davils.kiro.platform.terminal.cursor.CursorShape
import com.davils.kiro.platform.terminal.cursor.internal.CursorGrid
import com.davils.kiro.platform.terminal.mode.internal.Keyboard
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.mode.internal.ModeStates
import com.davils.kiro.platform.terminal.picture.internal.PictureData
import com.davils.kiro.platform.terminal.picture.internal.PictureStore
import com.davils.kiro.platform.terminal.picture.internal.StoredPicture
import com.davils.kiro.platform.terminal.screen.internal.Reflow
import com.davils.kiro.platform.terminal.screen.internal.Region
import com.davils.kiro.platform.terminal.screen.internal.Screen

private const val MOST_EVENTS: Int = 1_000

internal class Machine(val settings: TerminalSettings, size: TerminalSize, palette: TerminalPalette) {
    private val primary: Screen = Screen(columns = size.columns, rows = size.rows, historyLimit = settings.historyLines)
    private val alternate: Screen = Screen(columns = size.columns, rows = size.rows, historyLimit = 0)
    private val savedPrimary: CursorState = CursorState()
    private val savedAlternate: CursorState = CursorState()
    private val primaryKeyboard: Keyboard = Keyboard()
    private val alternateKeyboard: Keyboard = Keyboard()
    private val events: MutableList<TerminalEvent> = mutableListOf()

    val cursor: CursorState = CursorState()
    val modes: ModeStates = ModeStates()
    val tabs: Tabs = Tabs(size.columns)
    val colors: ColorTable = ColorTable(palette)
    val replies: Replies = Replies()
    val cursorGrid: CursorGrid = CursorGrid()
    val pictures: PictureStore = PictureStore(settings.pictureBytes)

    var size: TerminalSize = size
        private set

    var isAlternate: Boolean = false
        private set

    var region: Region = Region.full(columns = size.columns, rows = size.rows)
        private set

    var shape: CursorShape = settings.cursorShape

    val screen: Screen get() = alternate.takeIf { isAlternate } ?: primary

    val keyboard: Keyboard get() = alternateKeyboard.takeIf { isAlternate } ?: primaryKeyboard

    val columns: Int get() = size.columns

    val rows: Int get() = size.rows

    val row: Row get() = screen[cursor.y]

    val lineEnd: Int
        get() {
            val isInside = cursor.x < region.right && region.right < columns
            val end = region.right.takeIf { isInside } ?: columns
            return (end / 2).takeIf { row.lineSize != LineSize.Normal } ?: end
        }

    init {
        modes[Mode.CursorBlink] = settings.isCursorBlinking
    }

    fun tellDevice() {
        val plain = ReplyForm.PrimaryDeviceWithoutPictures.takeIf { !settings.isPictureShown }
        replies.sequence(plain ?: ReplyForm.PrimaryDevice)
    }

    fun tell(event: TerminalEvent) {
        if (events.size < MOST_EVENTS) events += event
    }

    fun takeEvents(): List<TerminalEvent> {
        if (events.isEmpty()) return emptyList()
        val taken = events.toList()
        events.clear()
        return taken
    }

    fun keep(picture: PictureData): StoredPicture? =
        pictures.add(data = picture, id = 0, number = 0, shown = ::picturesShown)

    fun picturesShown(): Set<StoredPicture> = (primary.pictures() + alternate.pictures()).toSet()

    fun place(x: Int, y: Int) {
        val isOrigin = cursor.isOrigin
        val top = region.top.takeIf { isOrigin } ?: 0
        val bottom = region.bottom.takeIf { isOrigin } ?: rows
        val left = region.left.takeIf { isOrigin } ?: 0
        val right = region.right.takeIf { isOrigin } ?: columns
        cursor.move(
            x = (left + x).coerceIn(minimumValue = left, maximumValue = right - 1),
            y = (top + y).coerceIn(minimumValue = top, maximumValue = bottom - 1),
        )
    }

    fun limitRows(top: Int, bottom: Int) {
        if (bottom - top < 2) return
        region = Region(top = top, bottom = bottom, left = region.left, right = region.right)
        place(x = 0, y = 0)
    }

    fun limitColumns(left: Int, right: Int) {
        if (right - left < 2) return
        region = Region(top = region.top, bottom = region.bottom, left = left, right = right)
        place(x = 0, y = 0)
    }

    fun freeColumns() {
        region = Region(top = region.top, bottom = region.bottom, left = 0, right = columns)
    }

    fun save() {
        cursor.isOrigin = modes[Mode.Origin]
        saved().take(cursor)
    }

    fun restore() {
        cursor.take(saved())
        modes[Mode.Origin] = cursor.isOrigin
        cursor.x = cursor.x.coerceAtMost(columns - 1)
        cursor.y = cursor.y.coerceAtMost(rows - 1)
    }

    fun show(isAlternate: Boolean) {
        this.isAlternate = isAlternate
        cursorGrid.clear()
        cursor.isWrapPending = false
    }

    fun clearScreen() {
        screen.clear(cursor.pen.back)
    }

    fun resize(size: TerminalSize) {
        val isSameGrid = size.columns == columns && size.rows == rows
        this.size = size
        cursorGrid.fit(size)
        if (isSameGrid) return
        val live = CursorState().also { copy -> copy.take(cursor) }
        val main = savedPrimary.takeIf { isAlternate } ?: live
        val reflow = Reflow(screen = primary, columns = size.columns, height = size.rows)
        reflow.run(main)
        alternate.cut(columns = size.columns, height = size.rows)
        region = Region.full(columns = size.columns, rows = size.rows)
        tabs.resize(size.columns)
        listOf(live, savedPrimary, savedAlternate).forEach { state -> fit(state) }
        cursor.take(live)
    }

    fun soften() {
        val isOld = modes[Mode.Alternate]
        modes.reset()
        modes[Mode.Alternate] = isOld
        modes[Mode.CursorBlink] = settings.isCursorBlinking
        shape = settings.cursorShape
        region = Region.full(columns = columns, rows = rows)
        cursor.pen.clear()
        cursor.charsets.reset()
        cursor.isOrigin = false
        cursor.isWrapPending = false
        saved().reset()
        keyboard.reset()
    }

    fun reset() {
        isAlternate = true
        soften()
        alternate.clear(0)
        isAlternate = false
        soften()
        modes[Mode.Alternate] = false
        colors.clear()
        tabs.reset()
        cursor.reset()
        primary.clear(0)
        pictures.clear()
        cursorGrid.reset()
    }

    private fun fit(state: CursorState) {
        state.x = state.x.coerceIn(minimumValue = 0, maximumValue = columns - 1)
        state.y = state.y.coerceIn(minimumValue = 0, maximumValue = rows - 1)
    }

    private fun saved(): CursorState = savedAlternate.takeIf { isAlternate } ?: savedPrimary
}
