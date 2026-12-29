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

package com.davils.kiro.gallery.demo

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import com.davils.kiro.gallery.fixture.click
import com.davils.kiro.gallery.fixture.shown
import com.davils.kiro.gallery.fixture.waitFor
import com.davils.kiro.gallery.fixture.waitForGone
import io.kotest.core.spec.style.FunSpec

private const val ARCHIVE: String = "Archive"

private const val SEND: String = "Send"

private const val DISCARD: String = "Discard the draft?"

private const val BACK: String = "Back"

private const val THIRD: String = "This is message 3."

private const val FIRST: String = "Message 1"

private const val ARCHIVED: String = "Nothing is archived yet."

@OptIn(ExperimentalTestApi::class)
class NavigationDemoTest : FunSpec({
    context("navigation demos") {
        test("show the stack of their window in an outlet") {
            shown(content = { OutletDemo() }) {
                waitFor(FIRST)
                click("Message 7")
                waitFor("This is message 7.")
                click("New message")
                waitFor(SEND)
                click(SEND)
                waitForGone(SEND)
            }
        }

        test("navigate from a menu in a sidebar and in a menu bar") {
            shown(content = { MenuSidebarDemo() }) {
                waitFor(ARCHIVE)
                click(ARCHIVE)
                waitFor(ARCHIVED)
            }
            shown(content = { NavigationMenuBarDemo() }) {
                waitFor("Mail")
                click("Mail")
                click(ARCHIVE)
                waitFor(ARCHIVED)
            }
        }

        test("show the place of a page in the menu and lead to the pages next to it") {
            shown(content = { MenuBreadcrumbDemo() }) {
                waitFor("Mail")
                click("Mail")
                waitFor(ARCHIVE)
                click(ARCHIVE)
                waitFor(ARCHIVED)
            }
        }

        test("walk the history with a breadcrumb and with buttons") {
            shown(content = { HistoryBreadcrumbDemo() }) {
                waitFor(FIRST)
                click("Message 2")
                waitFor("This is message 2.")
                click("Inbox")
                waitFor(FIRST)
            }
            shown(content = { HistoryButtonsDemo() }) {
                waitFor(FIRST)
                click("Message 3")
                waitFor(THIRD)
                click(onAllNodesWithContentDescription(BACK).onFirst())
                waitFor(FIRST)
                click(onAllNodesWithContentDescription("Forward").onFirst())
                waitFor(THIRD)
            }
        }

        test("switch sections that keep their own stacks") {
            shown(content = { SectionTabsDemo() }) {
                waitFor(FIRST)
                click(ARCHIVE)
                waitFor(ARCHIVED)
            }
        }

        test("ask before a guarded page is left") {
            shown(content = { LeaveDialogDemo() }) {
                waitFor(FIRST)
                click("Open draft")
                waitFor("This draft is not saved.")
                click(BACK)
                waitFor(DISCARD)
                click("Stay")
                waitForGone(DISCARD)
                click(BACK)
                waitFor(DISCARD)
                click("Leave")
                waitFor(FIRST)
            }
        }

        test("frame a window in each shell") {
            shown(content = { SidebarShellDemo() }) { waitFor(FIRST) }
            shown(content = { TabbedShellDemo() }) { waitFor(FIRST) }
            shown(content = { PlainShellDemo() }) { waitFor(FIRST) }
        }
    }
})
