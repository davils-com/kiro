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

import com.davils.kiro.platform.foreign.dbus.DbusConnection
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.platform.foreign.dbus.DbusWriter
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kore.core.annotation.DavilsInternal

private const val CLICKED: String = "clicked"

private const val EVENTS: String = "a(isvu)"

private const val IDS: String = "ai"

internal class TrayMenu(
    private val connection: DbusConnection,
    first: List<NativeMenuEntry>,
    private val post: (() -> Unit) -> Unit,
) {
    private var tree: MenuTree = MenuTree.Empty.next(first)

    val isThere: Boolean get() = !tree.isEmpty

    val methods: List<BusMethod> = listOf(
        method(member = "GetLayout", signature = "iias") { call -> layout(call) },
        method(member = "GetGroupProperties", signature = "aias") { call -> group(call) },
        method(member = "GetProperty", signature = "is") { call -> property(call) },
        method(member = "Event", signature = "isvu") { call -> event(call) },
        method(member = "EventGroup", signature = EVENTS) { call -> events(call) },
        method(member = "AboutToShow", signature = "i") { call -> shown(call) },
        method(member = "AboutToShowGroup", signature = IDS) { call -> shownGroup(call) },
    )

    suspend fun update(entries: List<NativeMenuEntry>) {
        val previous = tree
        val next = previous.next(entries)
        tree = next
        if (next.revision != previous.revision) return announceLayout(next.revision)
        val changed = next.changedFrom(previous)
        if (changed.isNotEmpty()) announce(changed = changed, previous = previous)
    }

    override fun toString(): String = "TrayMenu($tree)"

    private fun method(member: String, signature: String, answer: suspend (DbusMessage) -> Unit): BusMethod = BusMethod(
        path = BusNames.MENU_PATH,
        interfaceName = BusNames.MENU,
        member = member,
        signature = signature,
        answer = answer,
    )

    private suspend fun announceLayout(revision: Int) {
        signal(member = "LayoutUpdated", signature = "ui") {
            int(revision)
            int(tree.root.id)
        }
    }

    private suspend fun announce(changed: List<MenuNode>, previous: MenuTree) {
        val removed = changed.associate { node -> node.id to removedFrom(node, previous) }
        val gone = removed.filterValues { names -> names.isNotEmpty() }
        signal(member = "ItemsPropertiesUpdated", signature = "a(ia{sv})a(ias)") {
            array(Long.SIZE_BYTES) { changed.forEach { node -> node.writeProperties(this, emptySet()) } }
            array(Long.SIZE_BYTES) {
                gone.forEach { [id, names] ->
                    struct {
                        int(id)
                        strings(names)
                    }
                }
            }
        }
    }

    private fun removedFrom(node: MenuNode, previous: MenuTree): List<String> {
        val earlier = previous.node(node.id)
        return earlier?.let(node::removedSince).orEmpty()
    }

    private suspend fun signal(member: String, signature: String, write: DbusWriter.() -> Unit) {
        val _ = connection.emit(
            path = BusNames.MENU_PATH,
            interfaceName = BusNames.MENU,
            member = member,
            signature = signature,
            write = write,
        )
    }

    private suspend fun layout(call: DbusMessage) {
        val reader = call.reader()
        val node = tree.node(reader.int())
        val depth = reader.int()
        val names = reader.strings().toSet()
        if (node == null) return invalid(call)
        val _ = connection.reply(call, signature = "u${MenuNode.LAYOUT}") {
            int(tree.revision)
            node.writeLayout(this, names, depth)
        }
    }

    private suspend fun group(call: DbusMessage) {
        val reader = call.reader()
        val ids = idsOf(reader.read(IDS))
        val names = reader.strings().toSet()
        val asked = ids.takeUnless(List<Int>::isEmpty)?.mapNotNull(tree::node) ?: tree.all
        val _ = connection.reply(call, signature = "a(ia{sv})") {
            array(Long.SIZE_BYTES) { asked.forEach { node -> node.writeProperties(this, names) } }
        }
    }

    private suspend fun property(call: DbusMessage) {
        val reader = call.reader()
        val value = tree.node(reader.int())?.valueOf(reader.string()) ?: return invalid(call)
        val _ = connection.reply(call, signature = "v") { value.writeTo(this) }
    }

    private suspend fun event(call: DbusMessage) {
        val reader = call.reader()
        val isKnown = isHandled(id = reader.int(), event = reader.string())
        if (!isKnown) return invalid(call)
        val _ = connection.reply(call)
    }

    private suspend fun events(call: DbusMessage) {
        val happened = call.reader().read(EVENTS) as? List<*>
        val unknown = happened.orEmpty().mapNotNull { event -> unknownOf(event as? List<*>) }
        val _ = connection.reply(call, signature = IDS) { numbers(unknown) }
    }

    private fun unknownOf(event: List<*>?): Int? {
        val id = event?.firstOrNull() as? Int ?: return null
        val isKnown = isHandled(id = id, event = event.getOrNull(1) as? String)
        return id.takeUnless { isKnown }
    }

    private fun isHandled(id: Int, event: String?): Boolean {
        val node = tree.node(id) ?: return false
        node.action.takeIf { event == CLICKED }?.let(post)
        return true
    }

    private suspend fun shown(call: DbusMessage) {
        if (tree.node(call.reader().int()) == null) return invalid(call)
        val _ = connection.reply(call, signature = "b") { boolean(false) }
    }

    private suspend fun shownGroup(call: DbusMessage) {
        val unknown = idsOf(call.reader().read(IDS)).filter { id -> tree.node(id) == null }
        val _ = connection.reply(call, signature = "$IDS$IDS") {
            numbers(emptyList())
            numbers(unknown)
        }
    }

    private suspend fun invalid(call: DbusMessage) {
        val _ = connection.refuse(call, BusNames.INVALID_ARGUMENTS)
    }
}

private fun idsOf(value: Any?): List<Int> = (value as? List<*>).orEmpty().filterIsInstance<Int>()

private fun DbusWriter.numbers(values: List<Int>) {
    array(Int.SIZE_BYTES) { values.forEach(::int) }
}
