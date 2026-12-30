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

package com.davils.kiro.application.addon.navigation

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.guard.NavigationKind
import com.davils.kiro.application.addon.navigation.route.LinkRefusal
import com.davils.kiro.application.addon.navigation.window.WindowId
import com.davils.kiro.application.addon.navigation.workspace.ViewChange
import com.davils.kore.core.identity.UuidV7
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private const val HOME: String = "home"

private fun eventsOf(window: WindowId): List<NavigationEvent> = listOf(
    NavigationEvent.Navigated(window = window, destination = HOME, kind = NavigationKind.Navigate),
    NavigationEvent.Redirected(window = window, from = HOME, destination = "lock"),
    NavigationEvent.Denied(window = window, destination = HOME, denial = Denial.STACK_FULL),
    NavigationEvent.Blocked(window = window, destination = HOME),
    NavigationEvent.Revoked(window = window, entries = 1),
    NavigationEvent.Withdrawn(window = window, entries = 2),
    NavigationEvent.WindowOpened(window = window, kind = "main"),
    NavigationEvent.WindowClosed(window = window, kind = "main", reason = LeaveReason.Exit),
    NavigationEvent.LinkRejected(LinkRefusal.Fragment),
    NavigationEvent.Restored(windows = 3),
    NavigationEvent.ConditionEntered(window = window, destination = HOME),
    NavigationEvent.ConditionLeft(window = window, destination = HOME),
    NavigationEvent.ViewChanged(window = window, destination = HOME, change = ViewChange.Opened),
)

class NavigationEventTest : FunSpec({
    context("the events of the navigation") {
        test("compare their values and show their kind") {
            val window = WindowId(UuidV7.random())
            val events = eventsOf(window)
            val again = eventsOf(window)
            val other = eventsOf(WindowId(UuidV7.random()))
            events.zip(again).forEach { (event, same) ->
                event shouldBe same
                event.hashCode() shouldBe same.hashCode()
                event.toString() shouldBe same.toString()
                event shouldNotBe Unit
            }
            events.zip(other).count { (event, found) -> event != found } shouldBe events.size - 2
            events.map { event -> event.toString().substringBefore("(") } shouldBe listOf(
                "Navigated",
                "Redirected",
                "Denied",
                "Blocked",
                "Revoked",
                "Withdrawn",
                "WindowOpened",
                "WindowClosed",
                "LinkRejected",
                "Restored",
                "ConditionEntered",
                "ConditionLeft",
                "ViewChanged",
            )
            NavigationEvent.TOPIC.name.value shouldBe "kiro.navigation"
        }
    }
})
