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

import androidx.compose.ui.input.key.KeyShortcut
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.matchers.shouldBe
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val WHITE: Int = -1

private const val NAME: String = "Kiro"

private val Within: Duration = 5.seconds

internal class TrayStage(val shell: FakeShell, val tray: StatusNotifierTray, val seen: List<Boolean>) {
    val done: MutableList<String> = CopyOnWriteArrayList()

    fun show(vararg entries: NativeMenuEntry, tooltip: String = NAME, color: Int = WHITE) {
        update(entries = entries.toList(), tooltip = tooltip, color = color)
    }

    fun show(entries: List<NativeMenuEntry>) {
        update(entries = entries, tooltip = NAME, color = WHITE)
    }

    private fun update(entries: List<NativeMenuEntry>, tooltip: String, color: Int) {
        val content = TrayContent(
            id = "com.davils.kiro",
            tooltip = tooltip,
            pixmaps = listOf(TrayPixmap(size = 1, pixels = intArrayOf(color))),
            entries = entries,
            onAction = { done += "action" },
        )
        tray.update(content)
    }

    fun item(label: String, isEnabled: Boolean = true, shortcut: KeyShortcut? = null): NativeMenuEntry.Item =
        NativeMenuEntry.Item(label = label, isEnabled = isEnabled, shortcut = shortcut, onClick = { done += label })

    suspend fun isShown(isExpected: Boolean = true) {
        eventually(Within) { seen.lastOrNull() shouldBe isExpected }
    }

    suspend fun layout(depth: Int = -1): Pair<Int, List<*>> {
        val answer = shell.menu(member = "GetLayout", signature = "iias") {
            int(0)
            int(depth)
            strings(emptyList())
        }
        val reader = checkNotNull(answer).reader()
        return reader.int() to listOfAny(reader.read(MenuNode.LAYOUT))
    }

    suspend fun children(depth: Int = -1): List<List<*>> {
        val [_, root] = layout(depth)
        return listOfAny(root.last()).map(::listOfAny)
    }

    suspend fun click(id: Int, event: String = "clicked"): DbusMessage? =
        shell.menu(member = "Event", signature = "isvu") {
            int(id)
            string(event)
            variant("i") { int(0) }
            int(0)
        }

    suspend fun signal(member: String): DbusMessage {
        eventually(Within) { signals(member).isNotEmpty() shouldBe true }
        return signals(member).last()
    }

    fun signals(member: String): List<DbusMessage> = shell.bus.signals.filter { signal -> signal.member == member }

    suspend fun property(name: String): Any? {
        val answer = shell.standard(
            path = BusNames.ITEM_PATH,
            interfaceName = BusNames.PROPERTIES,
            member = "Get",
            signature = "ss",
        ) {
            string(BusNames.ITEM)
            string(name)
        }
        val reader = checkNotNull(answer).reader()
        return reader.value()
    }

    suspend fun pixmap(): List<*> {
        val pixmaps = listOfAny(property("IconPixmap"))
        return listOfAny(pixmaps.single())
    }

    suspend fun valuesOf(path: String, interfaceName: String): Map<String, Any?> {
        val answer = shell.standard(
            path = path,
            interfaceName = BusNames.PROPERTIES,
            member = "GetAll",
            signature = "s",
        ) { string(interfaceName) }
        val reader = checkNotNull(answer).reader()
        return reader.variants()
    }

    suspend fun described(path: String): String {
        val answer = shell.standard(
            path = path,
            interfaceName = BusNames.INTROSPECTABLE,
            member = "Introspect",
        )
        val reader = checkNotNull(answer).reader()
        return reader.string()
    }

    suspend fun point(member: String): String? {
        val answer = shell.item(member = member, signature = "ii") {
            int(1)
            int(2)
        }
        return checkNotNull(answer).errorName
    }

    companion object {
        fun listOfAny(value: Any?): List<*> = checkNotNull(value as? List<*>)
    }
}
