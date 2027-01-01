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

package com.davils.kiro.platform.terminal.picture.internal

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.picture.PictureCut
import com.davils.kiro.platform.terminal.text.internal.Base64Texts

private const val PERCENT: Float = 100f

internal class PictureFiles(private val machine: Machine, private val desk: PictureDesk) {
    private var open: Map<String, String> = emptyMap()
    private var collected: PictureBytes? = null

    fun whole(text: String) {
        val end = text.indexOf(':')
        if (end < 0) return
        val bytes = PictureBytes(machine.settings.pictureBytes)
        bytes.add(Base64Texts.decode(text.substring(end + 1)))
        show(keysOf(text.take(end)), bytes)
    }

    fun start(text: String) {
        open = keysOf(text)
        collected = PictureBytes(machine.settings.pictureBytes)
    }

    fun part(text: String) {
        collected?.add(Base64Texts.decode(text))
    }

    fun end() {
        collected?.let { bytes -> show(open, bytes) }
        collected = null
    }

    private fun keysOf(text: String): Map<String, String> = text.split(';').associate { part ->
        part.substringBefore('=') to part.substringAfter(delimiter = '=', missingDelimiterValue = "")
    }

    private fun show(keys: Map<String, String>, bytes: PictureBytes) {
        val isShown = machine.settings.isPictureShown && keys["inline"] == "1"
        val file = bytes.take().takeIf { isShown }
        val data = file?.let { content -> PictureData.ofFile(content, machine.settings.pictureBytes) } ?: return
        sizeOf(keys, data)?.let { size -> put(keys = keys, data = data, size = size) }
    }

    private fun put(keys: Map<String, String>, data: PictureData, size: PictureSize) {
        val stored = machine.keep(data) ?: return
        val placement = Placement(
            stored = stored,
            cut = PictureCut(x = 0, y = 0, width = data.width, height = data.height),
            size = size,
            column = machine.cursor.x,
            isCovered = true,
        )
        desk.put(placement, AfterPicture.Stay.takeIf { keys["doNotMoveCursor"] == "1" } ?: AfterPicture.Behind)
    }

    private fun sizeOf(keys: Map<String, String>, data: PictureData): PictureSize? {
        val width = cells(text = keys["width"], cell = desk.cellWidth, all = machine.columns)
        val height = cells(text = keys["height"], cell = desk.cellHeight, all = machine.rows)
        val own = data.width.toFloat() / desk.cellWidth
        val tall = data.height.toFloat() / desk.cellHeight
        val isKept = keys["preserveAspectRatio"] != "0"
        val fit = minOf(a = width?.div(own) ?: Float.MAX_VALUE, b = height?.div(tall) ?: Float.MAX_VALUE)
        val usual = minOf(a = 1f, b = machine.columns / own)
        val scale = fit.takeIf { width != null || height != null } ?: usual
        val isFree = !isKept && width != null && height != null
        return desk.sizeOf(
            width = width.takeIf { isFree } ?: (own * scale),
            height = height.takeIf { isFree } ?: (tall * scale),
        )
    }

    private fun cells(text: String?, cell: Int, all: Int): Float? {
        val digits = text?.takeWhile(Char::isDigit)
        val number = digits?.toFloatOrNull()?.takeIf { value -> value > 0 } ?: return null
        val units = mapOf("" to 1f, "px" to 1f / cell, "%" to all / PERCENT)
        return units[text.dropWhile(Char::isDigit)]?.times(number)
    }
}
