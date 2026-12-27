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

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kiro.ui.window.notification.NotificationSignal
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe

private const val ID: String = "mail"

private const val PERSON: Int = 0

private const val TIMEOUT: Int = 2

private const val REFUSED: Int = -1

private val spec: NotificationSpec = NotificationSpec(
    id = ID,
    title = "Mail",
    message = "Two new ones",
    urgency = NotificationUrgency.Normal,
    isSilent = false,
    buttons = listOf(NotificationButton(id = "read", label = "Read"), NotificationButton(id = "drop", label = "Drop")),
)

private fun reacted(react: ToastReactions.(String, Long) -> Unit): List<NotificationSignal> {
    val heard = mutableListOf<NotificationSignal>()
    val reactions = ToastReactions(heard::add)
    val toast = reactions.expect(spec)
    reactions.react(toast.tag, toast.number)
    return heard
}

class ToastReactionsTest : FunSpec({
    test("a button is pressed by its place, and anything else chooses the toast") {
        val heard = reacted { tag, number ->
            val places = listOf("$number:1", "$number:0", "$number", "$number:7", "", "read")
            places.forEach { arguments -> activated(tag, arguments) }
        }
        heard shouldContainExactly listOf(
            NotificationSignal.Pressed(id = ID, button = "drop"),
            NotificationSignal.Pressed(id = ID, button = "read"),
            NotificationSignal.Activated(ID),
            NotificationSignal.Activated(ID),
            NotificationSignal.Activated(ID),
            NotificationSignal.Activated(ID),
        )
    }

    test("a toast a person closes or Windows does not show is closed, once") {
        val closed = listOf(NotificationSignal.Closed(ID))
        reacted { tag, _ -> repeat(2) { dismissed(tag, PERSON) } } shouldContainExactly closed
        reacted { tag, _ -> repeat(2) { failed(tag, REFUSED) } } shouldContainExactly closed
    }

    test("a toast that went into the notification center can still be chosen") {
        val heard = reacted { tag, _ ->
            dismissed(tag, TIMEOUT)
            activated(tag, "")
        }
        heard shouldContainExactly listOf(NotificationSignal.Activated(ID))
    }

    test("a late click on a toast that another one replaced does nothing") {
        reacted { tag, number ->
            val next = expect(spec)
            listOf("$number:1", "$number").forEach { arguments -> activated(tag, arguments) }
            next.tag shouldBe tag
        }.shouldBeEmpty()
    }

    test("a toast nobody knows, a withdrawn one and a closed host say nothing") {
        reacted { _, _ -> activated(tag = "other", arguments = "") }.shouldBeEmpty()
        reacted { tag, _ ->
            forget(ID)
            activated(tag, "")
        }.shouldBeEmpty()
        reacted { tag, _ ->
            close()
            activated(tag, "")
            failed(tag, REFUSED)
        }.shouldBeEmpty()
    }
})
