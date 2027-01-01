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

private const val FIRST_ID: Long = 1L shl 31

internal class PictureStore(private val limit: Int) {
    private val kept: MutableList<StoredPicture> = mutableListOf()
    private var cost: Long = 0
    private var made: Long = 0
    private var nextId: Long = FIRST_ID

    val isVirtual: Boolean get() = kept.any(StoredPicture::isVirtual)

    fun add(data: PictureData, id: Long, number: Long, shown: () -> Set<StoredPicture>): StoredPicture? {
        if (id != 0L) withId(id)?.let(::remove)
        made += 1
        val picture = TerminalPicture(
            number = made,
            format = data.format,
            width = data.width,
            height = data.height,
            bytes = data.bytes,
        )
        val own = id.takeIf { given -> given != 0L || number == 0L } ?: nextId()
        val stored = StoredPicture(picture = picture, id = own, number = number)
        if (stored.cost > limit) return null
        if (cost + stored.cost > limit) makeRoom(stored.cost, shown())
        kept += stored
        cost += stored.cost
        return stored
    }

    fun withId(id: Long): StoredPicture? = kept.lastOrNull { stored -> id != 0L && stored.id == id }

    fun withNumber(number: Long): StoredPicture? = kept.lastOrNull { stored -> number != 0L && stored.number == number }

    fun within(ids: LongRange): List<StoredPicture> = kept.filter { stored -> stored.id != 0L && stored.id in ids }

    fun remove(stored: StoredPicture) {
        if (kept.remove(stored)) cost -= stored.cost
        stored.drop()
    }

    fun clear() {
        kept.toList().forEach(::remove)
    }

    private fun makeRoom(needed: Long, shown: Set<StoredPicture>) {
        val [hidden, seen] = kept.partition { stored -> stored !in shown && !stored.isVirtual }
        val [nameless, named] = hidden.partition { stored -> stored.id == 0L }
        nameless.forEach(::remove)
        (named + seen).forEach { stored -> if (cost + needed > limit) remove(stored) }
    }

    private fun nextId(): Long {
        while (withId(nextId) != null) nextId += 1
        nextId += 1
        return nextId - 1
    }
}
