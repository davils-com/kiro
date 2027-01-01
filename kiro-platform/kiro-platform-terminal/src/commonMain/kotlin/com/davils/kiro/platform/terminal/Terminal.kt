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

package com.davils.kiro.platform.terminal

import com.davils.kiro.platform.terminal.block.internal.BlockReader
import com.davils.kiro.platform.terminal.cell.TerminalLine
import com.davils.kiro.platform.terminal.color.TerminalColors
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.command.internal.CommandReader
import com.davils.kiro.platform.terminal.cursor.TerminalCursor
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.frame.TerminalCommand
import com.davils.kiro.platform.terminal.frame.TerminalFrame
import com.davils.kiro.platform.terminal.frame.TerminalPlace
import com.davils.kiro.platform.terminal.frame.TerminalRange
import com.davils.kiro.platform.terminal.frame.internal.FrameExtras
import com.davils.kiro.platform.terminal.frame.internal.FramePlace
import com.davils.kiro.platform.terminal.machine.internal.Emulator
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.ReplyForm
import com.davils.kiro.platform.terminal.mode.TerminalModes
import com.davils.kiro.platform.terminal.mode.internal.Mode
import com.davils.kiro.platform.terminal.mode.internal.ModesReader
import com.davils.kiro.platform.terminal.screen.internal.Region
import com.davils.kiro.platform.terminal.search.TerminalQuery
import com.davils.kiro.platform.terminal.text.internal.Reader
import kotlin.time.Clock

private const val MOST_MATCHES: Int = 10_000

private const val SEPARATORS: String = "\"'`()[]{}<>|;,"

/**
 * A terminal without a process and without a window: it reads what a program writes and keeps what has to be shown.
 *
 * It understands the sequences of xterm and the VT520 and many newer ones. An answer to a program is made of fixed
 * characters and numbers only and never holds a text that came from a program or a file.
 *
 * A terminal is used by one thread at a time. What [frame] returns never changes and can be read by every thread.
 *
 * @param settings how it behaves.
 * @param size how large it is at first.
 * @param palette its colors.
 * @param clock tells when a command starts and ends.
 * @constructor Creates an empty terminal.
 * @since 1.0.0
 */
public class Terminal(
    settings: TerminalSettings = TerminalSettings(),
    size: TerminalSize = TerminalSize.Default,
    palette: TerminalPalette = TerminalPalette.Dark,
    clock: Clock = Clock.System,
) {
    private val machine: Machine = Machine(settings = settings, size = size, palette = palette)
    private val emulator: Emulator = Emulator(machine, clock)

    /**
     * How large it is.
     *
     * @since 1.0.0
     */
    public val size: TerminalSize get() = machine.size

    /**
     * What the program wants from the keys and the mouse.
     *
     * @since 1.0.0
     */
    public val modes: TerminalModes get() = ModesReader.of(machine)

    /**
     * Whether a command of the shell runs, as far as the shell tells.
     *
     * @since 1.0.0
     */
    public val isCommandRunning: Boolean get() = emulator.log.running != null

    /**
     * The colors. A program that wants to know hears when they turn light or dark.
     *
     * @since 1.0.0
     */
    public var palette: TerminalPalette
        get() = machine.colors.base
        set(value) {
            val isTurned = value.isDark != machine.colors.base.isDark
            machine.colors.base = value
            if (isTurned && machine.modes[Mode.LookTold]) emulator.reports.tellLook()
        }

    /**
     * Reads what a program wrote. A sequence may end in a later call.
     *
     * @param bytes the output.
     * @param from the first byte to read.
     * @param to the byte after the last one to read.
     * @since 1.0.0
     */
    public fun feed(bytes: ByteArray, from: Int = 0, to: Int = bytes.size) {
        emulator.feed(bytes = bytes, from = from, to = to)
    }

    /**
     * Returns what has to be written to the program since the last call.
     *
     * @return the answers, empty for none.
     * @since 1.0.0
     */
    public fun takeReplies(): String = machine.replies.take()

    /**
     * Returns what happened since the last call.
     *
     * @return the events in their order.
     * @since 1.0.0
     */
    public fun takeEvents(): List<TerminalEvent> = machine.takeEvents()

    /**
     * Gives it another size. Long lines are wrapped anew, also those of the history.
     *
     * @param size the size.
     * @since 1.0.0
     */
    public fun resize(size: TerminalSize) {
        if (size == machine.size) return
        machine.resize(size)
        if (machine.modes[Mode.SizeTold]) emulator.modes.tellSize()
    }

    /**
     * Tells the program that the terminal gained or lost the focus, if it wants to know.
     *
     * @param isFocused whether it has the focus.
     * @since 1.0.0
     */
    public fun focus(isFocused: Boolean) {
        if (!machine.modes[Mode.FocusTold]) return
        machine.replies.sequence(ReplyForm.FocusIn.takeIf { isFocused } ?: ReplyForm.FocusOut)
    }

    /**
     * Returns what is shown.
     *
     * @param top the number of the first line to show, or `null` for the newest lines. It is brought into bounds.
     * @return the lines with everything that is needed to draw them.
     * @since 1.0.0
     */
    public fun frame(top: Long? = null): TerminalFrame {
        val screen = machine.screen
        val first = screen.history.dropped
        val start = (top ?: screen.top).coerceIn(minimumValue = first, maximumValue = screen.top)
        val reader = CommandReader(screen)
        return TerminalFrame(
            size = machine.size,
            place = FramePlace(top = start, first = first, bottom = screen.top),
            lines = List(machine.rows) { index -> lineAt(start + index) },
            cursor = cursor(),
            modes = modes,
            isAlternate = machine.isAlternate,
            colors = TerminalColors(palette = machine.colors.base, changes = machine.colors.changes),
            commands = reader.shown(top = start, rows = machine.rows),
            extras = FrameExtras(
                pictures = emulator.pictures.reader.shown(start),
                texts = BlockReader(screen).shown(start, machine.rows),
                cursors = emulator.cursors.shown(start),
            ),
        )
    }

    /**
     * Returns the text of some cells. Lines that were only wrapped are joined, and spaces at their ends are left out.
     *
     * @param range the cells.
     * @return the text.
     * @since 1.0.0
     */
    public fun text(range: TerminalRange): String = Reader(machine.screen).text(range)

    /**
     * Returns the word at a cell.
     *
     * @param place the cell.
     * @param separators the characters that end a word besides spaces.
     * @return its cells, or `null` when nothing is written there.
     * @since 1.0.0
     */
    public fun wordAt(place: TerminalPlace, separators: String = SEPARATORS): TerminalRange? =
        Reader(machine.screen).word(place, separators)

    /**
     * Returns the link a program put behind a cell.
     *
     * @param place the cell.
     * @return the link with all of its cells, or `null` for none.
     * @since 1.0.0
     */
    public fun linkAt(place: TerminalPlace): FoundLink? = Reader(machine.screen).link(place)

    /**
     * Returns the text at a cell that fits a pattern, such as an address. It may run over several lines. A
     * pattern that takes too long finds nothing.
     *
     * @param place the cell.
     * @param pattern what the text looks like.
     * @param trim cuts the end of a found text that does not belong to it, such as a full stop.
     * @return the text with its cells, or `null` when the cell belongs to none.
     * @since 1.0.0
     */
    public fun matchAt(
        place: TerminalPlace,
        pattern: Regex,
        trim: (text: String) -> String = { text -> text },
    ): FoundLink? = Reader(machine.screen).match(place, pattern, trim)

    /**
     * Returns the whole line at a cell, with all lines it was wrapped into.
     *
     * @param place the cell.
     * @return its cells.
     * @since 1.0.0
     */
    public fun lineOf(place: TerminalPlace): TerminalRange = Reader(machine.screen).whole(place)

    /**
     * Returns everything that is there, from the oldest line on.
     *
     * @return the cells.
     * @since 1.0.0
     */
    public fun all(): TerminalRange {
        val screen = machine.screen
        val last = screen.rows.indexOfLast { row -> row.isUsed }.coerceAtLeast(0)
        return TerminalRange.of(
            from = TerminalPlace(line = screen.history.dropped, column = 0),
            to = TerminalPlace(line = screen.top + last, column = machine.columns),
        )
    }

    /**
     * Looks for a text in the history and on the screen. It finds a text that was wrapped as well. A pattern that takes
     * too long for a line ends the search there.
     *
     * @param query what to look for.
     * @param limit how many places are returned at most, the newest ones.
     * @param lines the numbers of the lines to look in, or `null` for all.
     * @return the places from the oldest to the newest.
     * @since 1.0.0
     */
    public fun search(query: TerminalQuery, limit: Int = MOST_MATCHES, lines: LongRange? = null): List<TerminalRange> =
        Reader(machine.screen).search(
            query = query,
            limit = limit.coerceIn(minimumValue = 1, maximumValue = MOST_MATCHES),
            lines = lines ?: 0..Long.MAX_VALUE,
        )

    /**
     * Returns the next command above a line.
     *
     * @param line the number of the line.
     * @return the command, or `null` when there is none.
     * @since 1.0.0
     */
    public fun commandBefore(line: Long): TerminalCommand? = CommandReader(machine.screen).before(line)

    /**
     * Returns the next command below a line.
     *
     * @param line the number of the line.
     * @return the command, or `null` when there is none.
     * @since 1.0.0
     */
    public fun commandAfter(line: Long): TerminalCommand? = CommandReader(machine.screen).after(line)

    /**
     * Returns what a command wrote.
     *
     * @param command the command.
     * @return the cells, or `null` when it has not started or its lines are gone.
     * @since 1.0.0
     */
    public fun outputOf(command: TerminalCommand): TerminalRange? = CommandReader(machine.screen).output(command.line)

    /**
     * Forgets the history and every line above the cursor.
     *
     * @since 1.0.0
     */
    public fun clear() {
        val screen = machine.screen
        val region = Region.full(columns = machine.columns, rows = machine.rows)
        screen.scrollUp(region = region, count = machine.cursor.y, back = 0, isKept = false)
        machine.cursor.y = 0
        screen.history.clear()
    }

    /**
     * Starts anew, as after a program that left a mess. The history stays.
     *
     * @since 1.0.0
     */
    public fun reset() {
        emulator.reset()
    }

    /**
     * Shows the size.
     *
     * @return the terminal as text.
     * @since 1.0.0
     */
    override fun toString(): String = "Terminal(size=$size)"

    private fun lineAt(number: Long): TerminalLine = checkNotNull(machine.screen.lineAt(number)) { "No line" }.line()

    private fun cursor(): TerminalCursor = TerminalCursor(
        column = machine.cursor.x,
        line = machine.screen.top + machine.cursor.y,
        shape = machine.shape,
        isBlinking = machine.modes[Mode.CursorBlink],
        isShown = machine.modes[Mode.CursorShown],
    )
}
