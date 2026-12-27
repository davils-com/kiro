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

package com.davils.kiro.ui.markdown.internal

internal class NameMap<V : Any> {
    private val entries: MutableMap<Name, V> = mutableMapOf()

    val isEmpty: Boolean get() = entries.isEmpty()

    val names: List<String> get() = entries.keys.map(Name::text)

    operator fun get(name: String): V? = entries[Name(name)]

    operator fun set(name: String, value: V) {
        entries[Name(name)] = value
    }

    operator fun contains(name: String): Boolean = Name(name) in entries

    fun add(name: String, value: V): Boolean {
        val isNew = name !in this
        if (isNew) this[name] = value
        return isNew
    }

    fun remove(name: String) {
        entries -= Name(name)
    }

    fun and(other: NameMap<V>): NameMap<V> {
        val merged = NameMap<V>()
        merged.entries += entries
        merged.entries += other.entries.filterKeys { name -> name !in entries }
        return merged
    }

    fun within(names: List<String>): NameMap<V> {
        val kept = NameMap<V>()
        names.forEach { name -> this[name]?.let { value -> kept[name] = value } }
        return kept
    }

    override fun equals(other: Any?): Boolean = other is NameMap<*> && entries == other.entries

    override fun hashCode(): Int = entries.hashCode()

    override fun toString(): String = entries.toString()
}

internal fun List<String>.distinctNames(): List<String> {
    val seen = NameMap<Unit>()
    return filter { name -> seen.add(name = name, value = Unit) }
}
