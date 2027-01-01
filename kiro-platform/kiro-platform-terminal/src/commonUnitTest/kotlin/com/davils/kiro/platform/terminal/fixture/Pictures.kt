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

package com.davils.kiro.platform.terminal.fixture

import com.davils.kiro.platform.terminal.Terminal
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.kiro.platform.terminal.frame.ShownPicture
import com.davils.kiro.platform.terminal.picture.TerminalPicture
import kotlin.io.encoding.Base64

private const val FILE: Int = 40

private const val WIDTH_PLACE: Int = 18

private const val HEIGHT_PLACE: Int = 22

private const val SHIFT: Int = 8

private const val PIXEL: Int = 4

private const val HEAD: String = "0PNG\r\n\u001A\n"

private const val SIGN: Byte = -119

internal fun encoded(bytes: ByteArray): String = Base64.encode(bytes)

internal fun kitty(keys: String, bytes: ByteArray = ByteArray(0)): String = "${ESC}_G$keys;${encoded(bytes)}$ST"

internal fun pixels(width: Int, height: Int): ByteArray = ByteArray(width * height * PIXEL) { index -> index.toByte() }

internal fun kittyPixels(keys: String, width: Int, height: Int): String =
    kitty(keys = "$keys,s=$width,v=$height", bytes = pixels(width, height))

internal fun png(size: String): ByteArray {
    val bytes = HEAD.encodeToByteArray().copyOf(FILE)
    val [width, height] = size.split('x').map(String::toInt)
    bytes[0] = SIGN
    bytes[WIDTH_PLACE] = (width shr SHIFT).toByte()
    bytes[WIDTH_PLACE + 1] = width.toByte()
    bytes[HEIGHT_PLACE] = (height shr SHIFT).toByte()
    bytes[HEIGHT_PLACE + 1] = height.toByte()
    return bytes
}

internal fun sixel(text: String, parameters: String = ""): String = "$DCS${parameters}q$text$ST"

internal fun file(bytes: ByteArray, keys: String = "inline=1"): String = "${OSC}1337;File=$keys:${encoded(bytes)}$ST"

internal fun Terminal.pictures(): List<ShownPicture> = frame().pictures

internal fun Terminal.picture(): ShownPicture = pictures().single()

internal fun Terminal.where(): List<String> = pictures().map { shown -> "${shown.columns} ${shown.rows}" }

internal fun picturesAfter(text: String, settings: TerminalSettings = TerminalSettings()): List<ShownPicture> =
    terminal(settings = settings).run { say(text).pictures() }

internal fun partAfter(text: String): ShownPicture = picturesAfter(text).single()

internal fun pictureAfter(text: String): TerminalPicture = partAfter(text).picture

internal fun whereAfter(text: String): List<String> = terminal().run { say(text).where() }

internal fun TerminalPicture.size(): String = "${width}x$height"

internal fun TerminalPicture.pixel(x: Int, y: Int): String {
    val place = (y * width + x) * PIXEL
    val parts = bytes.slice(place until place + PIXEL).map { byte -> byte.toUByte() }
    return parts.joinToString(" ")
}

internal fun ShownPicture.cells(): String = area.run { "$left $top $width $height" }
