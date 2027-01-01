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

package com.davils.kiro.platform.terminal.parser.internal

import com.davils.kiro.platform.terminal.unicode.internal.Utf8Decoder

private const val BYTE: Int = 0xFF

private const val SPACE: Int = 0x20

private const val DELETE: Int = 0x7F

private const val CANCEL: Int = 0x18

private const val SUBSTITUTE: Int = 0x1A

private const val ESCAPE: Int = 0x1B

private const val BELL: Int = 0x07

private const val BACKSLASH: Int = 0x5C

private const val LAST_INTERMEDIATE: Int = 0x2F

private const val FIRST_PREFIX: Int = 0x3C

private const val LAST_PREFIX: Int = 0x3F

private const val FIRST_CONTROL: Int = 0x80

private const val LAST_CONTROL: Int = 0x9F

private val FINAL: IntRange = 0x40..0x7E

private val DIGITS: IntRange = 0x30..0x39

internal class SequenceParser(private val sink: SequenceSink, limit: Int) {
    private val decoder: Utf8Decoder = Utf8Decoder()
    private val header: SequenceHeader = SequenceHeader()
    private val parameters: SequenceParameters = SequenceParameters()
    private val collected: SequenceBytes = SequenceBytes(limit)
    private var state: ParserState = ParserState.Ground
    private var kind: TextKind = TextKind.Ignored
    private var isDevice: Boolean = false

    fun feed(bytes: ByteArray, from: Int, to: Int) {
        var index = from
        while (index < to) index = step(bytes = bytes, index = index, to = to)
    }

    fun reset() {
        decoder.reset()
        clear()
        state = ParserState.Ground
    }

    private fun step(bytes: ByteArray, index: Int, to: Int): Int = when (state) {
        ParserState.Ground -> ground(bytes = bytes, index = index, to = to)

        ParserState.Text -> collect(bytes = bytes, index = index, to = to)

        ParserState.TextEscape -> endText(bytes[index].toInt() and BYTE, index)

        ParserState.Escape,
        ParserState.EscapeIntermediate,
        ParserState.SequenceEntry,
        ParserState.SequenceParameter,
        ParserState.SequenceIntermediate,
        ParserState.SequenceIgnored,
        -> inside(bytes[index].toInt() and BYTE, index)
    }

    private fun inside(byte: Int, index: Int): Int {
        when {
            byte == CANCEL || byte == SUBSTITUTE || byte > DELETE -> state = ParserState.Ground
            byte == ESCAPE -> enterEscape()
            byte < SPACE -> sink.control(byte)
            byte < DELETE -> part(byte)
        }
        return index.takeIf { byte > DELETE } ?: index + 1
    }

    private fun part(byte: Int) {
        when (state) {
            ParserState.Escape -> escape(byte)
            ParserState.EscapeIntermediate -> escapeIntermediate(byte)
            ParserState.SequenceIgnored -> if (byte in FINAL) leaveIgnored()
            ParserState.SequenceIntermediate -> sequenceIntermediate(byte)
            ParserState.SequenceEntry, ParserState.SequenceParameter -> sequence(byte)
            ParserState.Ground, ParserState.Text, ParserState.TextEscape -> Unit
        }
    }

    private fun ground(bytes: ByteArray, index: Int, to: Int): Int {
        val byte = bytes[index].toInt() and BYTE
        if (decoder.isOpen) return continued(byte, index)
        val end = plainEnd(bytes = bytes, index = index, to = to)
        when {
            end > index -> sink.ascii(bytes = bytes, from = index, to = end)
            byte == ESCAPE -> enterEscape()
            byte < SPACE -> sink.control(byte)
            byte > DELETE && !decoder.lead(byte) -> sink.print(Utf8Decoder.REPLACEMENT)
        }
        return maxOf(a = end, b = index + 1)
    }

    private fun continued(byte: Int, index: Int): Int {
        if (!decoder.isContinuing(byte)) {
            decoder.reset()
            sink.print(Utf8Decoder.REPLACEMENT)
            return index
        }
        val code = decoder.next(byte)
        if (code != Utf8Decoder.PENDING && code !in FIRST_CONTROL..LAST_CONTROL) sink.print(code)
        return index + 1
    }

    private fun plainEnd(bytes: ByteArray, index: Int, to: Int): Int {
        var end = index
        while (end < to && bytes[end] in SPACE until DELETE) end += 1
        return end
    }

    private fun enterEscape() {
        clear()
        state = ParserState.Escape
    }

    private fun clear() {
        header.clear()
        parameters.clear()
        collected.clear()
        isDevice = false
    }

    private fun escape(byte: Int) {
        when (byte.toChar()) {
            '[' -> state = ParserState.SequenceEntry
            ']' -> enterText(TextKind.System)
            'P' -> enterDevice()
            '_' -> enterText(TextKind.Application)
            'X', '^' -> enterText(TextKind.Ignored)
            in ' '..'/' -> enterIntermediate(byte)
            in '0'..'~' -> endEscape(byte)
        }
    }

    private fun enterIntermediate(byte: Int) {
        header.intermediate = byte
        state = ParserState.EscapeIntermediate
    }

    private fun escapeIntermediate(byte: Int) {
        if (byte <= LAST_INTERMEDIATE) {
            header.prefix = byte
            return
        }
        endEscape(byte)
    }

    private fun endEscape(byte: Int) {
        state = ParserState.Ground
        header.final = byte
        sink.escape(header)
    }

    private fun sequence(byte: Int) {
        val isEntry = state == ParserState.SequenceEntry
        state = ParserState.SequenceParameter
        when {
            byte in DIGITS -> parameters.digit(byte - DIGITS.first)
            byte == ';'.code -> parameters.separate(isSubParameter = false)
            byte == ':'.code -> parameters.separate(isSubParameter = true)
            byte in FIRST_PREFIX..LAST_PREFIX -> prefix(byte, isEntry)
            byte <= LAST_INTERMEDIATE -> sequenceIntermediate(byte)
            byte in FINAL -> endSequence(byte)
        }
    }

    private fun prefix(byte: Int, isEntry: Boolean) {
        if (isEntry) header.prefix = byte
        if (!isEntry) state = ParserState.SequenceIgnored
    }

    private fun sequenceIntermediate(byte: Int) {
        if (byte <= LAST_INTERMEDIATE) {
            header.intermediate = byte
            state = ParserState.SequenceIntermediate
            return
        }
        if (byte in FINAL) return endSequence(byte)
        state = ParserState.SequenceIgnored
    }

    private fun endSequence(byte: Int) {
        header.final = byte
        if (isDevice) {
            isDevice = false
            state = ParserState.Text
            return
        }
        state = ParserState.Ground
        sink.sequence(header, parameters)
    }

    private fun leaveIgnored() {
        state = ParserState.Ground
        if (!isDevice) return
        isDevice = false
        kind = TextKind.Ignored
        state = ParserState.Text
    }

    private fun enterText(kind: TextKind) {
        this.kind = kind
        state = ParserState.Text
    }

    private fun enterDevice() {
        kind = TextKind.Device
        isDevice = true
        state = ParserState.SequenceEntry
    }

    private fun collect(bytes: ByteArray, index: Int, to: Int): Int {
        var end = index
        while (end < to && !isEnding(bytes[end].toInt() and BYTE)) end += 1
        if (kind != TextKind.Ignored) collected.add(source = bytes, from = index, to = end)
        if (end == to) return end
        when (bytes[end].toInt()) {
            ESCAPE -> state = ParserState.TextEscape
            BELL -> finishText()
            CANCEL, SUBSTITUTE -> state = ParserState.Ground
        }
        return end + 1
    }

    private fun isEnding(byte: Int): Boolean {
        val isRung = byte == BELL && kind == TextKind.System
        return isRung || byte == ESCAPE || byte == CANCEL || byte == SUBSTITUTE
    }

    private fun endText(byte: Int, index: Int): Int {
        val isEnd = byte == BACKSLASH
        if (isEnd) finishText()
        if (!isEnd) enterEscape()
        return (index + 1).takeIf { isEnd } ?: index
    }

    private fun finishText() {
        state = ParserState.Ground
        if (kind == TextKind.Ignored || collected.isTooLong) return
        sink.text(kind = kind, header = header, parameters = parameters, bytes = collected)
    }
}
