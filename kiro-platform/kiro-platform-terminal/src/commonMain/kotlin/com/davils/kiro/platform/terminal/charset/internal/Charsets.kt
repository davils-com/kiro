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

package com.davils.kiro.platform.terminal.charset.internal

private const val SETS: Int = 4

internal class Charsets {
    private val sets: Array<Charset> = Array(SETS) { Charset.Ascii }
    private var active: Int = 0
    private var single: Int = NONE

    val isPlain: Boolean get() = single == NONE && sets[active] == Charset.Ascii

    fun assign(place: Int, set: Charset) {
        sets[place] = set
    }

    fun shift(place: Int) {
        active = place
    }

    fun shiftOnce(place: Int) {
        single = place
    }

    fun map(code: Int): Int {
        val place = single.takeIf { chosen -> chosen != NONE } ?: active
        single = NONE
        return sets[place].of(code)
    }

    fun reset() {
        sets.fill(Charset.Ascii)
        active = 0
        single = NONE
    }

    fun take(other: Charsets) {
        other.sets.copyInto(sets)
        active = other.active
        single = other.single
    }

    private companion object {
        const val NONE: Int = -1
    }
}
