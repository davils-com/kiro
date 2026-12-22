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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.tray.linux.internal

import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kore.core.annotation.DavilsInternal

internal class MenuNode(
    val id: Int,
    private val properties: Map<String, BusValue>,
    val children: List<MenuNode>,
    val action: (() -> Unit)?,
) {
    fun changedFrom(previous: MenuNode): Boolean = properties != previous.properties

    fun removedSince(previous: MenuNode): List<String> {
        val gone = previous.properties.keys - properties.keys
        return gone.toList()
    }

    fun valueOf(name: String): BusValue? = properties[name]

    fun writeProperties(writer: DbusWriter, names: Set<String>) {
        val asked = properties.filterKeys { name -> names.isEmpty() || name in names }
        writer.struct {
            int(id)
            dictionary(asked.mapValues { [_, value] -> value.entry })
        }
    }

    fun writeLayout(writer: DbusWriter, names: Set<String>, depth: Int) {
        writer.struct {
            writeProperties(writer = this, names = names)
            array(1) { layersBelow(depth).forEach { child -> variant(LAYOUT) { child.write(this, names, depth) } } }
        }
    }

    override fun toString(): String = "MenuNode(id=$id, children=${children.size})"

    private fun layersBelow(depth: Int): List<MenuNode> = children.takeUnless { depth == 0 }.orEmpty()

    private fun write(writer: DbusWriter, names: Set<String>, depth: Int) {
        writeLayout(writer = writer, names = names, depth = depth - 1)
    }

    companion object {
        const val LAYOUT: String = "(ia{sv}av)"
    }
}
