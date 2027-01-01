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

import com.davils.kiro.platform.terminal.TerminalEvent
import com.davils.kiro.platform.terminal.block.internal.BlockTexts
import com.davils.kiro.platform.terminal.cell.TerminalLink
import com.davils.kiro.platform.terminal.command.internal.CommandLog
import com.davils.kiro.platform.terminal.command.internal.Titles
import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.parser.internal.SequenceBytes
import com.davils.kiro.platform.terminal.picture.internal.PictureFiles

private const val LONGEST_LINK: Int = 2_083

private const val LONGEST_ID: Int = 256

private const val LONGEST_CLIPBOARD: Int = 1_000_000

private const val LONGEST_TEXT: Int = 65_536

private const val MOST_DIGITS: Int = 5

private val LONG: Set<Int> = setOf(52, 1337)

internal class SystemTexts(
    private val machine: Machine,
    titles: Titles,
    log: CommandLog,
    private val pictures: PictureFiles,
    blocks: BlockTexts,
) {
    private val colors: ColorTexts = ColorTexts(machine)
    private val folders: FolderTexts = FolderTexts(machine)
    private val messages: MessageTexts = MessageTexts(machine, folders)
    private val shell: ShellTexts = ShellTexts(log, folders)

    private val commands: Map<Int, (String) -> Unit> = mapOf(
        0 to titles::change,
        2 to titles::change,
        4 to { text -> colors.indexes(text) },
        7 to folders::address,
        8 to ::link,
        9 to messages::short,
        22 to ::pointer,
        52 to ::clipboard,
        66 to blocks::run,
        99 to messages::kitty,
        104 to { text -> colors.restoreIndexes(text) },
        133 to shell::mark,
        633 to shell::editorMark,
        777 to messages::named,
        1337 to ::terminalTwo,
    )

    fun run(bytes: SequenceBytes) {
        val end = bytes.indexOf(';').takeIf { place -> place >= 0 } ?: bytes.size
        val number = bytes.text(from = 0, to = minOf(a = end, b = MOST_DIGITS)).toIntOrNull()
        val isTooLong = number !in LONG && bytes.size > LONGEST_TEXT
        if (number == null || end > MOST_DIGITS || isTooLong) return
        run(number, bytes.text(from = (end + 1).coerceAtMost(bytes.size)))
    }

    private fun run(number: Int, text: String) {
        if (number in ColorTexts.NAMED || number in ColorTexts.RESTORED) return colors.named(number, text)
        commands[number]?.invoke(text)
    }

    private fun link(text: String) {
        val split = text.indexOf(';')
        if (split < 0) return
        val target = text.substring(split + 1)
        val keys = text.take(split).split(':')
        val id = keys.firstOrNull { part -> part.startsWith("id=") }
        val isFine = target.length in 1..LONGEST_LINK && target.none { char -> char.isISOControl() || char == ' ' }
        val name = id?.run { removePrefix("id=").take(LONGEST_ID) }
        machine.cursor.pen.link = TerminalLink(target = target, id = name?.ifEmpty { null }).takeIf { isFine }
    }

    private fun pointer(text: String) {
        val name = text.takeIf { found -> found.length < LONGEST_ID && found.all { it in 'a'..'z' || it == '-' } }
        machine.tell(TerminalEvent.Pointer(name?.ifEmpty { null }))
    }

    private fun clipboard(text: String) {
        val data = text.substringAfter(delimiter = ';', missingDelimiterValue = "")
        if (!machine.settings.isClipboardWritable || data.isEmpty() || data == "?") return
        val decoded = Base64Texts.decode(data)?.decodeToString() ?: return
        if (decoded.length <= LONGEST_CLIPBOARD) machine.tell(TerminalEvent.Clipboard(decoded))
    }

    private fun terminalTwo(text: String) {
        val value = text.substringAfter(delimiter = '=', missingDelimiterValue = "")
        if (text.startsWith("CurrentDir=")) folders.path(value)
        if (text == "ClearScrollback") machine.screen.history.clear()
        if (text.startsWith("File=")) pictures.whole(value)
        if (text.startsWith("MultipartFile=")) pictures.start(value)
        if (text.startsWith("FilePart=")) pictures.part(value)
        if (text == "FileEnd") pictures.end()
    }
}
