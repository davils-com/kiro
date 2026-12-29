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

package com.davils.kiro.application.addon.navigation.window

import com.davils.kiro.application.addon.navigation.Limits
import com.davils.kiro.application.addon.navigation.fixture.Desk
import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.desk
import com.davils.kiro.application.addon.navigation.fixture.kindOf
import com.davils.kiro.application.addon.navigation.fixture.snapshotsOf
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.state.NavigationSnapshot
import com.davils.kiro.application.core.controller.NoController
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private val Main: WindowKind<NoController> = kindOf(id = "main")

private val Settings: WindowKind<NoController> = kindOf(id = "settings") { instances = WindowInstances.Single }

private val Tool: WindowKind<NoController> = kindOf(id = "tool")

private const val ROOT: String = "link /"

private val PLACE: WindowGeometry = WindowGeometry(x = 40, y = 20, width = 900, height = 700)

private val options: DeskOptions = DeskOptions(main = Main)

private suspend fun Desk.opened(kind: WindowKind<*>): WindowHandle =
    router.open(kind).shouldBeInstanceOf<WindowOpenResult.Opened>().window

class ChildWindowTest : FunSpec({
    coroutineTestScope = true

    context("a window of another kind than the main one") {
        test("belongs to the window it was opened from") {
            desk(options = options) {
                val main = opened(Main)
                val settings = opened(Settings)
                val tool = opened(Tool)

                main.parent shouldBe null
                settings.parent shouldBe main.id
                tool.parent shouldBe settings.id
            }
        }

        test("belongs to the main window it was opened from, of several") {
            desk(options = options) {
                val first = opened(Main)
                val second = opened(Main)
                router.focus(first) shouldBe true

                second.parent shouldBe null
                opened(Settings).parent shouldBe first.id
            }
        }

        test("has no parent while no window is open") {
            desk(options = options) { opened(Settings).parent shouldBe null }
        }

        test("belongs to the window that opens it again") {
            desk(options = options) {
                val first = opened(Main)
                val second = opened(Main)
                val settings = opened(Settings)
                settings.parent shouldBe second.id
                router.close(settings) shouldBe WindowCloseResult.Closed
                router.focus(first) shouldBe true

                opened(Settings).parent shouldBe first.id
            }
        }
    }

    context("the origin of a kind") {
        test("keeps a window from having a parent, or gives one to the main kind") {
            val free = kindOf(id = "free") { origin = WindowOrigin.State }
            val main = kindOf(id = "main") { origin = WindowOrigin.Parent }
            desk(options = DeskOptions(main = main)) {
                val first = opened(main)

                first.parent shouldBe null
                opened(free).parent shouldBe null
                router.focus(first) shouldBe true
                opened(main).parent shouldBe first.id
            }
        }

        test("is automatic unless it is set") {
            Settings.origin shouldBe WindowOrigin.Automatic
            Settings.memory shouldBe WindowMemory.Automatic
        }
    }

    context("the memory of a kind") {
        test("keeps the place of a child, or forgets that of the main kind") {
            val kept = kindOf(id = "kept") { memory = WindowMemory.Keep }
            val main = kindOf(id = "main") { memory = WindowMemory.Forget }
            desk(options = DeskOptions(main = main)) {
                val first = opened(main)
                val child = opened(kept)

                router.reportGeometry(first, PLACE) shouldBe false
                router.reportGeometry(child, PLACE) shouldBe true
                child.parent shouldBe first.id
                val captured = snapshotsOf(main, kept).capture()
                captured.windows.map { window -> window.geometry } shouldBe listOf(null, PLACE)
            }
        }
    }

    context("a kept place") {
        val kept = kindOf(id = "kept") { memory = WindowMemory.Keep }

        test("is where the next window of the kind opens once the last one closed") {
            desk(options = options) {
                val _ = opened(Main)
                val first = opened(kept)
                first.geometry.value shouldBe null
                router.reportGeometry(first, PLACE) shouldBe true
                opened(kept).geometry.value shouldBe null
                router.closeAll(LeaveReason.CloseWindow) shouldBe WindowCloseResult.Closed

                opened(kept).geometry.value shouldBe PLACE
                opened(kept).geometry.value shouldBe null
                opened(Tool).geometry.value shouldBe null
            }
        }

        test("outlives a restart of the application, also without an open window") {
            val text = MutableStateFlow("")
            desk(options = options) {
                val _ = opened(Main)
                val window = opened(kept)
                router.reportGeometry(window, PLACE) shouldBe true
                router.close(window) shouldBe WindowCloseResult.Closed
                val snapshot = snapshotsOf(Main, kept).capture()
                snapshot.places shouldBe mapOf(kept.id to PLACE)
                text.value = snapshot.text
            }
            desk(options = options) {
                val snapshot = checkNotNull(NavigationSnapshot.parse(text.value).getOrNull())
                snapshotsOf(Main, kept).restore(snapshot).size shouldBe 1

                opened(kept).geometry.value shouldBe PLACE
            }
        }

        test("is dropped once its kind forgets it, and kept while its kind is unknown") {
            val forgetting = kindOf(id = "kept") { memory = WindowMemory.Forget }
            desk(options = options) {
                val snapshot = NavigationSnapshot(windows = emptyList(), focus = 0, places = mapOf(kept.id to PLACE))
                snapshotsOf(Main).restore(snapshot) shouldBe emptyList()

                snapshotsOf(Main).capture().places shouldBe mapOf(kept.id to PLACE)
                snapshotsOf(Main, forgetting).capture().places shouldBe emptyMap()
                opened(forgetting).geometry.value shouldBe null
            }
        }

        test("is one of a bounded number, the oldest of which goes first") {
            desk(options = options) {
                val places = List(Limits.MAX_PLACES + 1) { index -> "kind$index" to PLACE }.toMap()
                val snapshot = NavigationSnapshot(windows = emptyList(), focus = 0, places = places)
                snapshotsOf(Main).restore(snapshot) shouldBe emptyList()

                snapshotsOf(Main).capture().places.keys shouldBe places.keys - "kind0"
            }
        }
    }

    context("the place of a child") {
        test("is never recorded, so that no snapshot keeps it") {
            desk(options = options) {
                val main = opened(Main)
                val settings = opened(Settings)

                router.reportGeometry(main, PLACE) shouldBe true
                router.reportGeometry(settings, PLACE) shouldBe false
                settings.geometry.value shouldBe null
                val captured = snapshotsOf(Main, Settings, Tool).capture()
                captured.windows.map { window -> window.geometry } shouldBe listOf(PLACE, null)
            }
        }

        test("is not restored from an older snapshot, and the child belongs to the main window") {
            val place = "geometry floating 40 20 900 700"
            val text = listOf(
                "kiro-navigation 2",
                "focus 0",
                "window main",
                place,
                ROOT,
                "window tool",
                place,
                ROOT,
                "window settings",
                place,
                ROOT,
            ).joinToString(separator = "\n")
            val snapshot = checkNotNull(NavigationSnapshot.parse(text).getOrNull())
            desk(options = options) {
                val restored = snapshotsOf(Main, Settings, Tool).restore(snapshot)
                val main = restored.first().id

                restored.map { window -> window.geometry.value } shouldBe listOf(PLACE, null, null)
                restored.map { window -> window.parent } shouldBe listOf(null, main, main)
            }
        }
    }
})
