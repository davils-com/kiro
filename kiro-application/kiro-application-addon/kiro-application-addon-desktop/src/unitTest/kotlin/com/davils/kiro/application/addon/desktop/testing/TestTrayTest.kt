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

package com.davils.kiro.application.addon.desktop.testing

import com.davils.kiro.application.addon.desktop.fixture.RecordingSession
import com.davils.kiro.application.addon.desktop.fixture.scoped
import com.davils.kiro.application.addon.desktop.tray.TrayEntry
import com.davils.kiro.application.addon.desktop.tray.TrayMenuScope
import com.davils.kiro.application.testing.testApplication
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val SYNC: String = "Sync"
private const val MORE: String = "More"
private const val QUIT: String = "Quit"
private const val RULE: String = "-"

private suspend fun withSession(block: (RecordingSession) -> Unit) {
    scoped { scope -> block(RecordingSession(testApplication(scope) {})) }
}

class TestTrayTest : FunSpec({
    context("the menu of a tray") {
        test("shows a separator only between two entries") {
            withSession { session ->
                val menu: TrayMenuScope.() -> Unit = {
                    separator()
                    item(label = SYNC, onClick = {})
                    separator()
                    contributions()
                    separator()
                    quit(QUIT)
                    separator()
                }
                TestTray(session = session, menu = menu).labels shouldBe listOf(SYNC, RULE, QUIT)
                val entry = TrayEntry { item(label = MORE, onClick = {}) }
                TestTray(session = session, entries = listOf(entry), menu = menu).labels shouldBe
                    listOf(SYNC, RULE, MORE, RULE, QUIT)
            }
        }

        test("puts entries that belong together into a submenu once there are enough of them") {
            withSession { session ->
                val one = TestTray(session) { group(MORE) { item(label = SYNC, onClick = {}) } }
                one.labels shouldBe listOf(SYNC)
                val two = TestTray(session) {
                    group(MORE) {
                        item(label = SYNC, onClick = {})
                        separator()
                        quit(QUIT)
                    }
                }
                two.labels shouldBe listOf("$MORE/$SYNC", "$MORE/$RULE", "$MORE/$QUIT")
                two.choose(QUIT) shouldBe false
                two.choose(MORE, QUIT) shouldBe true
                session.calls shouldBe listOf("quit")
                val always = TestTray(session) { group(label = MORE, minimum = 1) { item(label = SYNC, onClick = {}) } }
                always.labels shouldBe listOf("$MORE/$SYNC")
            }
        }
    }

    context("choosing an entry") {
        test("carries out every kind of entry and none that is disabled") {
            withSession { session ->
                val chosen = mutableListOf<String>()
                val tray = TestTray(session) {
                    checkbox(label = "Dark", checked = false, onCheckedChange = { value -> chosen += "dark $value" })
                    radio(label = "Large", value = 2, selected = 1, onSelect = { value -> chosen += "size $value" })
                    item(label = SYNC, onClick = { chosen += "sync" }, enabled = false)
                    label("Tools")
                }
                tray.choose("Dark") shouldBe true
                tray.choose("Large") shouldBe true
                listOf(SYNC, "Tools", "Missing").filter { label -> tray.choose(label) } shouldBe emptyList()
                chosen shouldBe listOf("dark true", "size 2")
            }
        }

        test("hands what an entry throws to the test") {
            withSession { session ->
                val tray = TestTray(session) { item(label = SYNC, onClick = { error("broken") }) }
                shouldThrow<IllegalStateException> { tray.choose(SYNC) }.message shouldBe "broken"
            }
        }
    }
})
