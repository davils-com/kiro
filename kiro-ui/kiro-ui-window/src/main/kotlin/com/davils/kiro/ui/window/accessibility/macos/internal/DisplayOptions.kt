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

import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.NativeLibrary
import com.davils.kiro.platform.foreign.macos.CocoaSystem
import com.davils.kiro.platform.foreign.macos.NotificationCenter
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.util.concurrent.CopyOnWriteArraySet

private const val APP_KIT: String = "/System/Library/Frameworks/AppKit.framework/AppKit"

private const val CHANGED: String = "NSWorkspaceAccessibilityDisplayOptionsDidChangeNotification"

@DavilsPlatformBinding
internal object DisplayOptions {
    private val listeners: MutableSet<() -> Unit> = CopyOnWriteArraySet()

    @Suppress("MissingUseCall")
    private val system: CocoaSystem by lazy { CocoaSystem() }

    private val observation: AutoCloseable? by lazy {
        system.observe(NotificationCenter.Workspace, CHANGED) { listeners.forEach { listener -> listener() } }
    }

    fun follow(listener: () -> Unit) {
        if (!NativeLibrary.isPresent) return
        if (observation != null) listeners += listener
    }

    fun leave(listener: () -> Unit) {
        listeners -= listener
    }

    fun workspace(): MemorySegment {
        val _ = Foreign.library(APP_KIT)
        return ObjectiveC.ask(ObjectiveC.type("NSWorkspace"), "sharedWorkspace")
    }
}
