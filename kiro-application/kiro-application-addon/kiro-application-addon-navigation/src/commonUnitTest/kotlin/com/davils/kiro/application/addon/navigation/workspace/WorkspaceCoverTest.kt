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

package com.davils.kiro.application.addon.navigation.workspace

import com.davils.kiro.application.addon.navigation.fixture.DeskOptions
import com.davils.kiro.application.addon.navigation.fixture.FilesRoute
import com.davils.kiro.application.addon.navigation.fixture.Lock
import com.davils.kiro.application.addon.navigation.fixture.MemoryWorkspace
import com.davils.kiro.application.addon.navigation.fixture.Notices
import com.davils.kiro.application.addon.navigation.fixture.ServerRoute
import com.davils.kiro.application.addon.navigation.fixture.conditionOf
import com.davils.kiro.application.addon.navigation.fixture.linksOf
import com.davils.kiro.application.addon.navigation.fixture.office
import com.davils.kiro.application.addon.navigation.fixture.officeKind
import com.davils.kiro.application.addon.navigation.fixture.page
import com.davils.kiro.application.addon.navigation.fixture.snapshotsOf
import com.davils.kiro.application.addon.navigation.link.LinkResult
import com.davils.kiro.application.addon.navigation.link.LinkTarget
import com.davils.kiro.application.addon.navigation.stack.NavigationResult
import com.davils.kiro.application.addon.navigation.window.WindowOpenResult
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.MutableStateFlow

private const val MORE: Long = 3L

private val TEXT: String = listOf("kiro-workspace 1", "view #1 Server", "link /servers/1", "main", "group #1 #1")
    .joinToString(separator = "\n")

class WorkspaceCoverTest : FunSpec({
    coroutineTestScope = true

    context("a redirect of the application") {
        test("covers every tab until it ends, and nothing else opens meanwhile") {
            val locked = MutableStateFlow(false)
            office(Lock, Notices, options = DeskOptions(conditions = listOf(conditionOf(locked)))) {
                val _ = server(1)
                val _ = server(2)
                val part = popOut("#2")
                val entry = part.page
                workspace.covered.value shouldBe false

                locked.value = true
                settle()
                workspace.covered.value shouldBe true
                window.page?.route shouldBe FilesRoute
                val hold = window.pages.hold.value
                hold?.entry shouldBe window.page?.id
                server(MORE).shouldBeInstanceOf<NavigationResult.Denied>()
                window.pages.setStack(listOf(ServerRoute(id = MORE))).isSuccess shouldBe false
                views.map { view -> view.id }.toSet() shouldBe setOf("#1", "#2", Notices.id)

                locked.value = false
                settle()
                workspace.covered.value shouldBe false
                window.page?.route shouldBe ServerRoute(id = 1)
                part.page shouldBe entry
            }
        }

        test("keeps the tabs of a restored workspace closed until it ends") {
            val locked = MutableStateFlow(true)
            val store = MemoryWorkspace(TEXT)
            val kind = officeKind { store { _ -> store } }
            office(Lock, options = DeskOptions(conditions = listOf(conditionOf(locked))), kind = kind) {
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Waiting>()
                window.page?.route shouldBe FilesRoute
                locked.value = false
                settle()
                viewOf("#1").state.value.shouldBeInstanceOf<WorkspaceViewState.Open>()
                window.page?.route shouldBe ServerRoute(id = 1)
            }
        }
    }

    context("a link") {
        test("opens a tab in the first window, also from another one in front") {
            val kind = officeKind()
            office(kind = kind) {
                val links = desk.linksOf(kind)
                val opened = links.open(text = "/servers/1", target = LinkTarget.Focused)
                opened.shouldBeInstanceOf<LinkResult.Navigated>().navigation.isSuccess shouldBe true
                val _ = server(2)
                val part = popOut("#2")
                links.linkOf(part)?.text shouldBe "/servers/2"
                links.linkOf(window)?.text shouldBe "/servers/1"
                val _ = links.open(text = "/servers/3", target = LinkTarget.Focused)
                groups shouldBe listOf(listOf("#1", "#3"), listOf("#2"))
                val _ = links.open(text = "/servers/4", target = LinkTarget.Window(window.id))
                groups shouldBe listOf(listOf("#1", "#3", "#4"), listOf("#2"))
            }
        }
    }

    context("a window with a workspace") {
        test("opens on a route as one tab over its start") {
            val kind = officeKind(id = "other")
            office {
                val opened = desk.router.open(kind = kind, route = ServerRoute(id = 1))
                val other = opened.shouldBeInstanceOf<WindowOpenResult.Opened>().window
                settle()
                other.page?.route shouldBe ServerRoute(id = 1)
                val state = other.workspace?.state
                state?.run { value.views.size } shouldBe 1
                groups shouldBe emptyList()
            }
        }

        test("is one window of a snapshot of the application") {
            val kind = officeKind()
            office(kind = kind) {
                val _ = server(1)
                val _ = popOut("#1")
                val snapshot = desk.snapshotsOf(kind).capture()
                snapshot.windows.map { found -> found.links.map { link -> link.text } } shouldBe listOf(listOf("/"))
                snapshot.focus shouldBe 0
            }
        }
    }
})
