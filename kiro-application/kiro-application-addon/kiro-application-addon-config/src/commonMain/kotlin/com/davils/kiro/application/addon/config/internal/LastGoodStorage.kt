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

package com.davils.kiro.application.addon.config.internal

import com.davils.konfig.store.storage.ConfigStorage
import com.davils.konfig.store.storage.Resource
import com.davils.konfig.store.storage.ResourceArea
import com.davils.konfig.store.storage.ResourceRead
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class LastGoodStorage(
    private val storage: ConfigStorage,
    private val isFailing: (String) -> Boolean,
) : ConfigStorage by storage {
    private val texts: MutableStateFlow<Map<String, Seen>> = MutableStateFlow(emptyMap())

    override suspend fun read(resource: Resource, maxSize: Long): ResourceRead {
        val read = storage.read(resource, maxSize)
        val isText = resource.area == ResourceArea.Config && read !is ResourceRead.Failed
        if (!isText) return read
        observe(resource.name, read)
        val seen = texts.value[resource.name]?.takeIf { known -> known.isHeld && known.isOf(read) }
        return seen?.good ?: read
    }

    fun fingerprintOf(names: Set<String>): Map<String, String?> =
        names.associateWith { name -> texts.value[name]?.let { seen -> stampOf(seen.last) } }

    fun accept(names: Set<String>) {
        texts.update { current ->
            current + current.filterKeys { name -> name in names }.mapValues { [_, seen] -> seen.accepted() }
        }
    }

    fun hold(names: Set<String>): Boolean {
        val before = texts.value
        val held = before.filter { [name, seen] -> name in names && !seen.isHeld && !seen.isOf(seen.good) }
        texts.update { current -> current + held.mapValues { [_, seen] -> seen.copy(isHeld = true) } }
        return held.isNotEmpty()
    }

    fun release(names: Set<String>) {
        texts.update { current ->
            current.mapValues { [name, seen] -> seen.copy(isHeld = seen.isHeld && name !in names) }
        }
    }

    fun isNewer(names: Set<String>, version: Int): Boolean {
        val reads = names.mapNotNull { name -> texts.value[name]?.last }
        return reads.any { read -> StoredVersion.isNewer(read = read, version = version) }
    }

    fun isHolding(names: Set<String>): Boolean = names.any { name -> texts.value[name]?.isHeld == true }

    private fun observe(name: String, read: ResourceRead) {
        texts.update { current ->
            val known = current[name] ?: Seen(last = read, good = ResourceRead.Absent, isHeld = false)
            current + (name to known.next(read, isKept = known.isHeld || isFailing(name)))
        }
    }

    private class Seen(val last: ResourceRead, val good: ResourceRead, val isHeld: Boolean) {
        fun isOf(read: ResourceRead): Boolean = stampOf(last) == stampOf(read)

        fun next(read: ResourceRead, isKept: Boolean): Seen {
            if (isOf(read)) return this
            return Seen(last = read, good = good.takeIf { isKept } ?: last, isHeld = false)
        }

        fun accepted(): Seen = Seen(last = last, good = last, isHeld = false)

        fun copy(isHeld: Boolean): Seen = Seen(last = last, good = good, isHeld = isHeld)
    }

    private companion object {
        fun stampOf(read: ResourceRead): String = when (read) {
            is ResourceRead.Present -> "${read.stamp}"
            is ResourceRead.TooLarge -> "${read.size}"
            is ResourceRead.Failed, ResourceRead.Absent -> ""
        }
    }
}
