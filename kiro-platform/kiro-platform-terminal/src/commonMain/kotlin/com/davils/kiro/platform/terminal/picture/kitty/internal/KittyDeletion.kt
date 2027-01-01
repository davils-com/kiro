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

package com.davils.kiro.platform.terminal.picture.kitty.internal

import com.davils.kiro.platform.terminal.machine.internal.Machine
import com.davils.kiro.platform.terminal.picture.internal.PictureSlice
import com.davils.kiro.platform.terminal.picture.internal.StoredPicture

internal class KittyDeletion(private val machine: Machine) {
    private val cursor = machine.cursor

    private val onScreen: Map<Char, (KittyKeys) -> (y: Int, slice: PictureSlice) -> Boolean> = mapOf(
        'a' to { _ -> { _, _ -> true } },
        'c' to { _ -> { y, slice -> y == cursor.y && slice.holds(cursor.x) } },
        'p' to { keys -> { y, slice -> isAt(keys = keys, y = y, slice = slice) } },
        'q' to { keys ->
            { y, slice -> isAt(keys = keys, y = y, slice = slice) && slice.placement.depth == keys.signed("z") }
        },
        'x' to { keys -> { _, slice -> slice.holds(keys.pixels("x") - 1) } },
        'y' to { keys -> { y, _ -> y == keys.pixels("y") - 1 } },
        'z' to { keys -> { _, slice -> slice.placement.depth == keys.signed("z") } },
    )

    fun run(keys: KittyKeys) {
        val letter = keys.letter(key = "d", default = 'a')
        val isFreed = letter.isUpperCase()
        when (val kind = letter.lowercaseChar()) {
            'i' -> machine.pictures.withId(keys.number("i"))?.let { stored -> delete(stored, keys, isFreed) }
            'n' -> machine.pictures.withNumber(keys.number("I"))?.let { stored -> delete(stored, keys, isFreed) }
            'r' -> within(keys).forEach { stored -> clear(stored, isFreed) }
            in onScreen -> shown(onScreen.getValue(kind)(keys), isFreed)
        }
    }

    private fun isAt(keys: KittyKeys, y: Int, slice: PictureSlice): Boolean =
        y == keys.pixels("y") - 1 && slice.holds(keys.pixels("x") - 1)

    private fun within(keys: KittyKeys): List<StoredPicture> =
        machine.pictures.within(keys.number("x")..keys.number("y"))

    private fun delete(stored: StoredPicture, keys: KittyKeys, isFreed: Boolean) {
        val place = keys.number("p")
        if (place == 0L) return clear(stored, isFreed)
        stored.remove(place)
        if (isFreed) free(stored)
    }

    private fun clear(stored: StoredPicture, isFreed: Boolean) {
        stored.clear()
        if (isFreed) machine.pictures.remove(stored)
    }

    private fun shown(isMeant: (y: Int, slice: PictureSlice) -> Boolean, isFreed: Boolean) {
        val found = machine.screen.rows.flatMapIndexed { y, row -> row.slices.filter { slice -> isMeant(y, slice) } }
        val placements = found.map(PictureSlice::placement).toSet()
        placements.filter { placement -> placement.isShown && !placement.isCovered }.forEach { placement ->
            placement.isEnded = true
            if (isFreed) free(placement.stored)
        }
    }

    private fun free(stored: StoredPicture) {
        if (stored !in machine.picturesShown() && !stored.isVirtual) machine.pictures.remove(stored)
    }
}
