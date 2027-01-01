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

package com.davils.kiro.platform.terminal.text.internal

import com.davils.kiro.platform.terminal.cell.internal.StyleBits
import com.davils.kiro.platform.terminal.command.internal.SettingCommands
import com.davils.kiro.platform.terminal.command.internal.StyleNumbers
import com.davils.kiro.platform.terminal.machine.internal.KnownCapability
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.machine.internal.ReplyForm
import com.davils.kiro.platform.terminal.machine.internal.ReplyText
import com.davils.kiro.platform.terminal.parser.internal.SequenceBytes
import com.davils.kiro.platform.terminal.parser.internal.SequenceHeader

private const val LONGEST: Int = 4_096

private const val RADIX: Int = 16

private const val MOST: Int = 32

internal class DeviceTexts(private val machine: Machine, settings: SettingCommands) {
    private val replies = machine.replies

    private val known: Map<String, () -> Unit> = mapOf(
        "m" to { replies.raw(ReplyText.style(StyleNumbers.of(machine.cursor.pen))) },
        "r" to { replies.sequence(ReplyForm.Margins, machine.region.top + 1, machine.region.bottom) },
        "s" to { replies.sequence(ReplyForm.SideMargins, machine.region.left + 1, machine.region.right) },
        " q" to { replies.sequence(ReplyForm.CursorShape, settings.shapeNumber()) },
        "t" to { replies.sequence(ReplyForm.Lines, machine.rows) },
        "\"q" to ::protection,
        "\"p" to { replies.sequence(ReplyForm.Conformance) },
    )

    fun run(header: SequenceHeader, bytes: SequenceBytes) {
        if (bytes.size > LONGEST || header.final != 'q'.code) return
        val text = bytes.text()
        if (header.intermediate == '$'.code) setting(text)
        if (header.intermediate == '+'.code) capabilities(text)
    }

    private fun capabilities(text: String) {
        val names = text.split(';')
        names.take(MOST).forEach(::capability)
    }

    private fun setting(name: String) {
        val answer = known[name] ?: { replies.sequence(ReplyForm.UnknownSetting) }
        answer()
    }

    private fun protection() {
        val isProtected = machine.cursor.pen.style and StyleBits.PROTECTED != 0
        replies.sequence(ReplyForm.Protection, 1.takeIf { isProtected } ?: 0)
    }

    private fun capability(name: String) {
        val codes = name.chunked(2).map { pair -> pair.toIntOrNull(RADIX)?.toChar() }
        val key = codes.filterNotNull().joinToString(separator = "")
        val known = KnownCapability.of(key).takeIf { null !in codes }
        if (known == null) return replies.sequence(ReplyForm.UnknownCapability)
        replies.raw(ReplyText.capability(known))
    }
}
