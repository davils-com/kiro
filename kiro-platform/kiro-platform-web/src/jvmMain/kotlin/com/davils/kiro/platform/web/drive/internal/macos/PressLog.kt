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

package com.davils.kiro.platform.web.drive.internal.macos

import java.lang.foreign.MemorySegment

internal class PressLog(
    private val onDropped: (MemorySegment) -> Unit,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private class Entry(val time: Long, val stamp: Double, val press: MemorySegment?)

    private val entries = ArrayDeque<Entry>()

    val isEmpty: Boolean get() = entries.isEmpty()

    fun note(stamp: Double, press: MemorySegment?): Boolean {
        val last = entries.lastOrNull()?.takeIf { entry -> entry.stamp == stamp }
        val isKnown = last != null && (last.press != null || press == null)
        if (isKnown) return false
        if (last != null) entries.removeLast()
        entries.addLast(Entry(time = last?.time ?: now(), stamp = stamp, press = press))
        if (entries.size > LONGEST) drop(entries.removeFirst())
        return press != null
    }

    fun take(at: Long): MemorySegment? {
        val index = entries.indexOfLast { entry -> entry.time <= at }
        if (index < 0) return null
        repeat(index) { drop(entries.removeFirst()) }
        return entries.removeFirst().press
    }

    fun clear() {
        while (!isEmpty) drop(entries.removeFirst())
    }

    private fun drop(entry: Entry) {
        entry.press?.let(onDropped)
    }

    private companion object {
        const val LONGEST: Int = 16
    }
}
