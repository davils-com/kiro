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

import com.davils.kiro.platform.terminal.block.internal.BlockTexts
import com.davils.kiro.platform.terminal.command.internal.CommandLog
import com.davils.kiro.platform.terminal.command.internal.CommandTable
import com.davils.kiro.platform.terminal.command.internal.ControlCommands
import com.davils.kiro.platform.terminal.command.internal.CursorCommands
import com.davils.kiro.platform.terminal.command.internal.EditCommands
import com.davils.kiro.platform.terminal.command.internal.EraseCommands
import com.davils.kiro.platform.terminal.command.internal.EscapeCommands
import com.davils.kiro.platform.terminal.command.internal.ModeCommands
import com.davils.kiro.platform.terminal.command.internal.RectangleCommands
import com.davils.kiro.platform.terminal.command.internal.ReportCommands
import com.davils.kiro.platform.terminal.command.internal.SettingCommands
import com.davils.kiro.platform.terminal.command.internal.Titles
import com.davils.kiro.platform.terminal.cursor.internal.CursorGridCommands
import com.davils.kiro.platform.terminal.parser.internal.SequenceBytes
import com.davils.kiro.platform.terminal.parser.internal.SequenceHeader
import com.davils.kiro.platform.terminal.parser.internal.SequenceParameters
import com.davils.kiro.platform.terminal.parser.internal.SequenceParser
import com.davils.kiro.platform.terminal.parser.internal.SequenceSink
import com.davils.kiro.platform.terminal.parser.internal.TextKind
import com.davils.kiro.platform.terminal.picture.internal.PictureCommands
import com.davils.kiro.platform.terminal.text.internal.DeviceTexts
import com.davils.kiro.platform.terminal.text.internal.SystemTexts
import kotlin.time.Clock

internal class Emulator(private val machine: Machine, clock: Clock) : SequenceSink {
    private val writer: Writer = Writer(machine)
    private val titles: Titles = Titles(machine)
    private val moves: CursorCommands = CursorCommands(machine)
    private val erasing: EraseCommands = EraseCommands(machine)
    private val settings: SettingCommands = SettingCommands(machine)
    private val controls: ControlCommands = ControlCommands(machine = machine, writer = writer, moves = moves)
    private val escapes: EscapeCommands = EscapeCommands(machine = machine, writer = writer, reset = ::reset)
    private val parser: SequenceParser = SequenceParser(this, machine.settings.sequenceBytes)
    private val device: DeviceTexts = DeviceTexts(machine, settings)

    val modes: ModeCommands = ModeCommands(machine)
    val reports: ReportCommands = ReportCommands(machine, titles)
    val log: CommandLog = CommandLog(machine, clock)

    val cursors: CursorGridCommands = CursorGridCommands(machine)
    val pictures: PictureCommands = PictureCommands(machine, writer::index)

    private val system: SystemTexts = SystemTexts(
        machine = machine,
        titles = titles,
        log = log,
        pictures = pictures.files,
        blocks = BlockTexts(machine, writer),
    )

    private val table: CommandTable = CommandTable(
        listOf(
            moves.table,
            erasing.table,
            EditCommands(machine, writer).table,
            modes.table,
            reports.table,
            RectangleCommands(machine, erasing).table,
            settings.table,
            pictures.table,
            cursors.table,
        ),
    )

    fun feed(bytes: ByteArray, from: Int, to: Int) {
        parser.feed(bytes = bytes, from = from, to = to)
    }

    fun reset() {
        machine.reset()
        titles.clear()
    }

    override fun ascii(bytes: ByteArray, from: Int, to: Int) {
        writer.ascii(bytes = bytes, from = from, to = to)
    }

    override fun print(codePoint: Int) {
        writer.print(codePoint)
    }

    override fun control(code: Int) {
        controls.run(code)
    }

    override fun escape(header: SequenceHeader) {
        escapes.run(header)
    }

    override fun sequence(header: SequenceHeader, parameters: SequenceParameters) {
        table.run(header, parameters)
    }

    override fun text(kind: TextKind, header: SequenceHeader, parameters: SequenceParameters, bytes: SequenceBytes) {
        if (kind == TextKind.System) system.run(bytes)
        if (kind == TextKind.Application) pictures.application(bytes)
        if (kind != TextKind.Device) return
        val isSixel = header.final == 'q'.code && header.intermediate == 0
        if (isSixel) return pictures.sixel(parameters, bytes)
        device.run(header, bytes)
    }
}
