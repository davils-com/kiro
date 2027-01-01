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

import com.davils.kiro.platform.terminal.picture.TerminalPicture

private const val MOST_PLACES: Int = 1_024

internal class StoredPicture(picture: TerminalPicture, val id: Long, val number: Long) {
    private val places: MutableMap<Long, Placement> = linkedMapOf()
    private val virtual: MutableMap<Long, VirtualPlace> = linkedMapOf()

    var picture: TerminalPicture? = picture
        private set

    var era: Int = 0
        private set

    val isVirtual: Boolean get() = virtual.isNotEmpty()

    val cost: Long = picture.bytes.size + OVERHEAD

    fun add(placement: Placement) {
        if (placement.number == 0L) return
        remove(placement.number)
        places[placement.number] = placement
        if (places.size > MOST_PLACES) places.remove(places.keys.first())
    }

    fun add(number: Long, place: VirtualPlace) {
        virtual[number] = place
        if (virtual.size > MOST_PLACES) virtual.remove(virtual.keys.first())
    }

    fun virtualOf(number: Long): VirtualPlace? = virtual[number] ?: virtual.values.firstOrNull().takeIf { number == 0L }

    fun remove(number: Long) {
        places.remove(number)?.isEnded = true
        virtual.remove(number)
    }

    fun clear() {
        era += 1
        places.clear()
        virtual.clear()
    }

    fun drop() {
        clear()
        picture = null
    }

    companion object {
        const val OVERHEAD: Long = 1_024
    }
}
