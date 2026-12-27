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

package com.davils.kiro.ui.window.notification.macos.internal

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kiro.ui.window.notification.NotificationCapabilities
import com.davils.kiro.ui.window.notification.NotificationHost
import com.davils.kiro.ui.window.notification.NotificationPermission
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.lang.foreign.MemorySegment
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val SOUND_AND_ALERT: Long = 2L or 4L

private const val FOREGROUND: Long = 4L

private const val CUSTOM_DISMISS: Long = 1L

private const val NOT_DETERMINED: Long = 0L

private const val DENIED: Long = 1L

private const val SETTINGS: String = "getNotificationSettingsWithCompletionHandler:"

private val ANSWER: Duration = 5.seconds

@DavilsPlatformBinding
internal class MacosHost(private val center: MemorySegment) : NotificationHost {
    private val calls: Mutex = Mutex()
    private val asking: Mutex = Mutex()
    private val categories: MutableMap<String, List<NotificationButton>> = LinkedHashMap()

    override val capabilities: NotificationCapabilities =
        NotificationCapabilities(hasButtons = true, isReplacing = true, isResponsive = true)

    override suspend fun permission(): NotificationPermission = calls.withLock { current() }

    override suspend fun requestPermission(): NotificationPermission = asking.withLock {
        val before = permission()
        if (before == NotificationPermission.Undecided) {
            val answer = isolated {
                MacosCallbacks.asking { block ->
                    val message = "requestAuthorizationWithOptions:completionHandler:"
                    ObjectiveC.pooled { ObjectiveC.tell(center, message, SOUND_AND_ALERT, block) }
                }
            }
            val _ = answer.getOrNull()?.await()
        }
        permission()
    }

    override suspend fun show(spec: NotificationSpec): Boolean = calls.withLock {
        val added = isolated { MacosCallbacks.adding { block -> ObjectiveC.pooled { add(spec, block) } } }
        withTimeoutOrNull(ANSWER) { added.getOrNull()?.await() } ?: false
    }

    override suspend fun withdraw(id: String) {
        val _ = attempted { ObjectiveC.pooled { remove(id) } }
    }

    override suspend fun close() {
        MacosCallbacks.detach()
    }

    override fun toString(): String = "MacosHost"

    private suspend fun current(): NotificationPermission {
        val status = isolated {
            MacosCallbacks.settings { block ->
                ObjectiveC.pooled { ObjectiveC.tell(center, SETTINGS, block) }
            }
        }
        val known = mapOf(
            NOT_DETERMINED to NotificationPermission.Undecided,
            DENIED to NotificationPermission.Denied,
        )
        val answer = withTimeoutOrNull(ANSWER) { status.getOrNull()?.await() } ?: DENIED
        return known[answer] ?: NotificationPermission.Granted
    }

    private fun add(spec: NotificationSpec, block: MemorySegment) {
        val content = ObjectiveC.ask(ObjectiveC.type("UNMutableNotificationContent"), "new")
        try {
            fill(content = content, spec = spec)
            val request = requestOf(id = spec.id, content = content)
            ObjectiveC.tell(center, "addNotificationRequest:withCompletionHandler:", request, block)
        } finally {
            ObjectiveC.release(content)
        }
    }

    private fun requestOf(id: String, content: MemorySegment): MemorySegment = ObjectiveC.ask(
        ObjectiveC.type("UNNotificationRequest"),
        "requestWithIdentifier:content:trigger:",
        ObjectiveC.string(id),
        content,
        MemorySegment.NULL,
    )

    private fun fill(content: MemorySegment, spec: NotificationSpec) {
        ObjectiveC.tell(content, "setTitle:", ObjectiveC.string(spec.title))
        ObjectiveC.tell(content, "setBody:", ObjectiveC.string(spec.message))
        ObjectiveC.tell(content, "setCategoryIdentifier:", ObjectiveC.string(categoryOf(spec.buttons)))
        ObjectiveC.tell(content, "setInterruptionLevel:", levelOf(spec.urgency))
        val sound = ObjectiveC.type("UNNotificationSound")
        if (!spec.isSilent) ObjectiveC.tell(content, "setSound:", ObjectiveC.ask(sound, "defaultSound"))
    }

    private fun categoryOf(buttons: List<NotificationButton>): String {
        val id = categoryIdOf(buttons)
        if (id in categories) return id
        categories[id] = buttons
        while (categories.size > MAX_CATEGORIES) categories.remove(categories.keys.first())
        val known = categories.map { [name, shown] -> category(name, shown) }
        val set = ObjectiveC.ask(ObjectiveC.type("NSSet"), "setWithArray:", ObjectiveC.array(known))
        ObjectiveC.tell(center, "setNotificationCategories:", set)
        return id
    }

    private fun category(id: String, buttons: List<NotificationButton>): MemorySegment {
        val actions = buttons.map { button ->
            ObjectiveC.ask(
                ObjectiveC.type("UNNotificationAction"),
                "actionWithIdentifier:title:options:",
                ObjectiveC.string(button.id),
                ObjectiveC.string(button.label),
                FOREGROUND,
            )
        }
        return ObjectiveC.ask(
            ObjectiveC.type("UNNotificationCategory"),
            "categoryWithIdentifier:actions:intentIdentifiers:options:",
            ObjectiveC.string(id),
            ObjectiveC.array(actions),
            ObjectiveC.array(emptyList()),
            CUSTOM_DISMISS,
        )
    }

    private fun remove(id: String) {
        val ids = ObjectiveC.array(listOf(ObjectiveC.string(id)))
        ObjectiveC.tell(center, "removePendingNotificationRequestsWithIdentifiers:", ids)
        ObjectiveC.tell(center, "removeDeliveredNotificationsWithIdentifiers:", ids)
    }

    private companion object {
        const val MAX_CATEGORIES: Int = 64
    }
}

private fun levelOf(urgency: NotificationUrgency): Long = when (urgency) {
    NotificationUrgency.Low -> 0L
    NotificationUrgency.Normal, NotificationUrgency.Critical -> 1L
}
