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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import com.davils.kiro.platform.foreign.dbus.DbusMessage
import com.davils.kiro.ui.components.menubar.native.NativeMenuEntry
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val LAYOUT_UPDATED: String = "LayoutUpdated"

private const val LABEL: String = "label"

private const val OPEN: String = "Open"

private const val TITLE: String = "Title"

private const val QUIT: String = "Quit"

private const val LAST: String = "Export"

private const val PROTOCOL: Int = 3

private const val INVALID: String = "org.freedesktop.DBus.Error.InvalidArgs"

private const val RED: Int = -65_536

private const val UNKNOWN: Int = 9_999

private val Within: Duration = 5.seconds

private val Short: Duration = 100.milliseconds

private val Red: ByteArray = byteArrayOf(-1, -1, 0, 0)

private suspend fun staged(
    prepare: FakeShell.() -> Unit = {},
    grace: Duration = 1.minutes,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    test: suspend TrayStage.() -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    FakeShell().use { shell ->
        shell.prepare()
        shell.bus.start(scope)
        val seen = CopyOnWriteArrayList<Boolean>()
        val tray = StatusNotifierTray(
            environment = shell.bus.environment,
            dispatcher = dispatcher,
            grace = grace,
            pause = 20.milliseconds,
            post = { action -> action() },
        )
        val _ = scope.launch { tray.run { isShown -> seen += isShown } }
        TrayStage(shell = shell, tray = tray, seen = seen).test()
    }
    scope.cancel()
}

private fun read(answer: DbusMessage?, type: String): Any? {
    val reader = answer?.reader()
    return reader?.read(type)
}

private fun checkbox(onCheckedChange: (Boolean) -> Unit): NativeMenuEntry = NativeMenuEntry.Checkbox(
    label = LABEL,
    isChecked = true,
    isEnabled = true,
    shortcut = null,
    onCheckedChange = onCheckedChange,
)

private fun idOf(node: List<*>): Int = checkNotNull(node.first() as? Int)

private fun labelOf(node: List<*>): Any? = propertiesOf(node)[LABEL]

private fun propertiesOf(node: List<*>): Map<*, *> = checkNotNull(node[1] as? Map<*, *>)

class StatusNotifierTrayTest : FunSpec({
    context("the icon of a Linux desktop") {
        test("registers with its unique name and shows") {
            staged {
                show()
                isShown()

                shell.registrations shouldBe listOf(":1.42")
                seen shouldBe listOf(true)
            }
        }

        test("describes itself") {
            staged {
                show(tooltip = "Kiro\u0000 1")
                isShown()

                property("Id") shouldBe "com.davils.kiro"
                property(TITLE) shouldBe "Kiro 1"
                property("ToolTip") shouldBe listOf("", emptyList<Any>(), "Kiro 1", "")
                property("Menu") shouldBe "/NO_DBUSMENU"
                val pixmap = pixmap()
                pixmap.take(2) shouldBe listOf(1, 1)
                pixmap.last() shouldBe byteArrayOf(-1, -1, -1, -1)
            }
        }

        test("answers for every property, its description and a ping") {
            staged {
                show(item(OPEN))
                isShown()
                val ping = shell.standard(
                    path = BusNames.ITEM_PATH,
                    interfaceName = BusNames.PEER,
                    member = "Ping",
                )
                val names = valuesOf(path = BusNames.ITEM_PATH, interfaceName = BusNames.ITEM).keys

                names shouldContainAll listOf("Status", "ItemIsMenu", "Menu")
                valuesOf(path = BusNames.MENU_PATH, interfaceName = BusNames.MENU)["Version"] shouldBe PROTOCOL
                described(BusNames.ITEM_PATH) shouldContain BusNames.ITEM
                described("/") shouldContain "StatusNotifierItem"
                checkNotNull(ping).type shouldBe DbusMessage.REPLY
            }
        }

        test("changes no property for others") {
            staged {
                show()
                isShown()
                val answer = shell.standard(
                    path = BusNames.ITEM_PATH,
                    interfaceName = BusNames.PROPERTIES,
                    member = "Set",
                    signature = "ssv",
                ) {
                    string(BusNames.ITEM)
                    string(TITLE)
                    variant("s") { string("Other") }
                }

                checkNotNull(answer).errorName shouldBe BusNames.READ_ONLY
                property(TITLE) shouldBe "Kiro"
            }
        }

        test("runs the action when it is activated and ignores the other gestures") {
            staged {
                show()
                isShown()

                point("Activate") shouldBe null
                point("SecondaryActivate") shouldBe null
                point("ContextMenu") shouldBe null
                done shouldBe listOf("action")
                shell.item(member = "Activate", signature = "s") { string("a") }?.errorName shouldBe INVALID
                shell.item(member = "Explode")?.errorName shouldBe "org.freedesktop.DBus.Error.UnknownMethod"
            }
        }

        test("announces a new tooltip, a new image and a new menu") {
            staged {
                show()
                isShown()
                show(item(OPEN), tooltip = "Two", color = RED)

                signal("NewToolTip").path shouldBe BusNames.ITEM_PATH
                signal("NewTitle").path shouldBe BusNames.ITEM_PATH
                signal("NewIcon").path shouldBe BusNames.ITEM_PATH
                signal("NewMenu").path shouldBe BusNames.ITEM_PATH
                pixmap().last() shouldBe Red
                property("Menu") shouldBe BusNames.MENU_PATH
            }
        }
    }

    context("the menu of a Linux desktop") {
        test("holds every kind of entry") {
            staged {
                show(
                    item("Open_file", shortcut = KeyShortcut(key = Key.O, ctrl = true, shift = true)),
                    NativeMenuEntry.Separator,
                    checkbox {},
                    NativeMenuEntry.Radio(
                        label = "Dark",
                        isSelected = false,
                        isEnabled = false,
                        shortcut = null,
                        onSelect = {},
                    ),
                    NativeMenuEntry.Menu(label = "More", isEnabled = true, entries = listOf(item("Deep"))),
                )
                isShown()
                val [file, line, check, radio, more] = children()

                propertiesOf(file) shouldBe
                    mapOf(LABEL to "Open__file", "shortcut" to listOf(listOf("Control", "Shift", "o")))
                propertiesOf(line) shouldBe mapOf("type" to "separator")
                propertiesOf(check) shouldBe
                    mapOf(LABEL to LABEL, "toggle-type" to "checkmark", "toggle-state" to 1)
                propertiesOf(radio) shouldBe
                    mapOf(LABEL to "Dark", "enabled" to false, "toggle-type" to "radio", "toggle-state" to 0)
                propertiesOf(more) shouldBe mapOf(LABEL to "More", "children-display" to "submenu")
                val deep = TrayStage.listOfAny(more.last())
                labelOf(TrayStage.listOfAny(deep.single())) shouldBe "Deep"
            }
        }

        test("is cut at the depth the desktop asks for") {
            staged {
                show(NativeMenuEntry.Menu(label = "More", isEnabled = true, entries = listOf(item("Deep"))))
                isShown()

                val cut = children(depth = 1).single()
                cut.last() shouldBe emptyList<Any>()
                children(depth = 0).shouldBeEmpty()
            }
        }

        test("runs what a person clicks, and nothing that is disabled or gone") {
            staged {
                val checked = mutableListOf<Boolean>()
                show(
                    item(OPEN),
                    item("Off", isEnabled = false),
                    checkbox { isOn -> checked += isOn },
                )
                isShown()
                val ids = children().map(::idOf)
                ids.forEach { id -> click(id)?.errorName shouldBe null }
                click(ids.first(), event = "hovered")?.errorName shouldBe null

                done shouldBe listOf(OPEN)
                checked shouldBe listOf(false)
                click(UNKNOWN)?.errorName shouldBe INVALID
            }
        }

        test("answers in groups") {
            staged {
                show(item(OPEN), item(QUIT))
                isShown()
                val ids = children().map(::idOf)
                val events = shell.menu(member = "EventGroup", signature = "a(isvu)") {
                    array(Long.SIZE_BYTES) {
                        (ids + UNKNOWN).forEach { id ->
                            struct {
                                int(id)
                                string("clicked")
                                variant("i") { int(0) }
                                int(0)
                            }
                        }
                    }
                }
                val group = shell.menu(member = "GetGroupProperties", signature = "aias") {
                    array(Int.SIZE_BYTES) { int(ids.last()) }
                    strings(listOf(LABEL))
                }
                val about = shell.menu(member = "AboutToShowGroup", signature = "ai") {
                    array(Int.SIZE_BYTES) { listOf(0, UNKNOWN).forEach(::int) }
                }

                read(events, "ai") shouldBe listOf(UNKNOWN)
                done shouldBe listOf(OPEN, QUIT)
                read(group, "a(ia{sv})") shouldBe listOf(listOf(ids.last(), mapOf(LABEL to QUIT)))
                val reader = checkNotNull(about).reader()
                reader.read("ai") shouldBe emptyList<Any>()
                reader.read("ai") shouldBe listOf(UNKNOWN)
                val label = shell.menu(member = "GetProperty", signature = "is") {
                    int(ids.first())
                    string(LABEL)
                }
                read(label, "v") shouldBe OPEN
                val shown = shell.menu(member = "AboutToShow", signature = "i") { int(0) }
                read(shown, "b") shouldBe false
            }
        }

        test("keeps its ids when only a text changes, and tells which") {
            staged {
                show(item(OPEN, isEnabled = false), item(QUIT))
                isShown()
                val [revision, _] = layout()
                val before = children().map(::idOf)
                show(item("Close"), item(QUIT))
                val reader = signal("ItemsPropertiesUpdated").reader()

                reader.read("a(ia{sv})") shouldBe listOf(listOf(before.first(), mapOf(LABEL to "Close")))
                reader.read("a(ias)") shouldBe listOf(listOf(before.first(), listOf("enabled")))
                layout().first shouldBe revision
                children().map(::idOf) shouldBe before
            }
        }

        listOf(
            "swap" to listOf(QUIT, OPEN, LAST),
            "move up" to listOf(QUIT, LAST, "Help"),
            "move down" to listOf("Help", OPEN, QUIT),
        ).forEach { [name, labels] ->
            test("gives new ids when entries of one kind $name") {
                staged {
                    show(item(OPEN), item(QUIT), item(LAST))
                    isShown()
                    val old = children().map(::idOf)
                    show(labels.map { label -> item(label) })
                    val _ = signal(LAYOUT_UPDATED)

                    old.forEach { id -> click(id)?.errorName shouldBe INVALID }
                    done.shouldBeEmpty()
                    click(idOf(children().first()))?.errorName.shouldBeNull()
                    eventually(Within) { done shouldBe labels.take(1) }
                }
            }
        }

        test("gives new ids when an entry with a key takes the place of another one, and keeps them for a new text") {
            staged {
                val keyed = { label: String, key: String ->
                    item(label).copy(key = key)
                }
                show(keyed(OPEN, "file"))
                isShown()
                val old = idOf(children().single())
                show(keyed(LAST, "file"))
                val _ = signal("ItemsPropertiesUpdated")
                idOf(children().single()) shouldBe old
                show(keyed(LAST, "other"))
                val _ = signal(LAYOUT_UPDATED)

                click(old)?.errorName shouldBe INVALID
                done.shouldBeEmpty()
            }
        }

        test("gives new ids when its entries change, so that a late click hits nothing else") {
            staged {
                show(item(OPEN))
                isShown()
                val old = idOf(children().single())
                show(NativeMenuEntry.Separator, item("Delete"))
                val reader = signal(LAYOUT_UPDATED).reader()

                reader.int() shouldBe layout().first
                reader.int() shouldBe 0
                click(old)?.errorName shouldBe INVALID
                done.shouldBeEmpty()
            }
        }
    }

    context("a desktop whose tray comes and goes") {
        test("is told to have none without a watcher, and has one as soon as it starts") {
            staged(prepare = { owner = null }, grace = Short) {
                show()
                isShown(isExpected = false)
                shell.changeOwner(":1.8")
                isShown()

                seen shouldBe listOf(false, true)
            }
        }

        test("registers again after its shell started again, without telling so") {
            staged {
                show()
                isShown()
                shell.changeOwner(null)
                shell.changeOwner(":1.9")

                eventually(Within) { shell.registrations.size shouldBe 2 }
                eventually(Within) { seen.last() shouldBe true }
                seen.all { isShown -> isShown } shouldBe true
            }
        }

        test("has none while nobody hosts the icons") {
            staged(prepare = { isHosting = false }, grace = Short) {
                show()
                isShown(isExpected = false)
                shell.isHosting = true
                shell.bus.signal(
                    path = BusNames.WATCHER_PATH,
                    interfaceName = BusNames.WATCHER,
                    member = "StatusNotifierHostRegistered",
                )
                isShown()

                shell.registrations.size shouldBe 1
            }
        }

        test("has none when the watcher refuses the icon") {
            staged(prepare = { isRefusing = true }, grace = Short) {
                show()
                isShown(isExpected = false)
            }
        }

        test("is found again after the bus ended the connection") {
            staged {
                show()
                isShown()
                shell.bus.send(ByteArray(size = 16))

                eventually(Within) { shell.registrations.size shouldBe 2 }
                isShown()
            }
        }

        test("leaves the bus when it is no longer needed") {
            val scope = CoroutineScope(SupervisorJob())
            FakeShell().use { shell ->
                shell.bus.start(scope)
                val seen = CopyOnWriteArrayList<Boolean>()
                val tray = StatusNotifierTray(environment = shell.bus.environment)
                TrayStage(shell = shell, tray = tray, seen = seen).show()
                val running = scope.launch { tray.run { isShown -> seen += isShown } }
                eventually(Within) { seen.lastOrNull() shouldBe true }
                running.cancel()

                withTimeoutOrNull(Within) { running.join() } shouldBe Unit
            }
            scope.cancel()
        }

        test("has none without a bus") {
            val seen = CopyOnWriteArrayList<Boolean>()
            val scope = CoroutineScope(SupervisorJob())
            val tray = StatusNotifierTray(environment = { null }, grace = 20.milliseconds)
            val _ = scope.launch { tray.run { isShown -> seen += isShown } }

            eventually(Within) { seen shouldBe listOf(false) }
            "$tray" shouldBe "StatusNotifierTray(isShown=false)"
            scope.cancel()
        }
    }
})
