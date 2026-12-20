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

package com.davils.kiro.ui.window.accessibility.macos.internal

import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
import com.davils.kiro.ui.window.notification.macos.internal.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout
import java.util.concurrent.CopyOnWriteArraySet

private const val APP_KIT: String = "/System/Library/Frameworks/AppKit.framework/AppKit"

private const val OBSERVER: String = "KiroDisplayOptionsObserver"

private const val CHANGED: String = "NSWorkspaceAccessibilityDisplayOptionsDidChangeNotification"

private const val RECEIVE: String = "displayOptionsChanged:"

private const val PARAMETERS: Int = 3

@DavilsPlatformBinding
internal object DisplayOptions {
    private val listeners: MutableSet<() -> Unit> = CopyOnWriteArraySet()

    private val observer: MemorySegment by lazy {
        val receive = Foreign.callback(List(PARAMETERS) { ValueLayout.ADDRESS }) {
            val told = isolated { listeners.forEach { listener -> listener() } }
            told.getOrNull()
        }
        val type = ObjectiveC.subclass(name = OBSERVER, types = "v@:@", methods = mapOf(RECEIVE to receive))
        val created = ObjectiveC.ask(type, "new")
        ObjectiveC.tell(
            ObjectiveC.ask(workspace(), "notificationCenter"),
            "addObserver:selector:name:object:",
            created,
            ObjectiveC.selector(RECEIVE),
            ObjectiveC.string(CHANGED),
            MemorySegment.NULL,
        )
        created
    }

    fun follow(listener: () -> Unit) {
        if (!Foreign.isAllowed) return
        val isObserved = ObjectiveC.pooled { observer.address() } != 0L
        if (isObserved) listeners += listener
    }

    fun leave(listener: () -> Unit) {
        listeners -= listener
    }

    fun workspace(): MemorySegment {
        val _ = Foreign.library(APP_KIT)
        return ObjectiveC.ask(ObjectiveC.type("NSWorkspace"), "sharedWorkspace")
    }
}
