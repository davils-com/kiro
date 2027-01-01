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

package com.davils.kiro.application.addon.navigation.window.internal

import com.davils.kiro.application.addon.navigation.guard.internal.RedirectCondition
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.addon.navigation.stack.internal.RouterEnvironment
import com.davils.kiro.application.addon.navigation.stack.internal.Target
import com.davils.kiro.application.addon.navigation.window.WindowKind
import com.davils.kiro.application.addon.navigation.window.WindowMemory
import com.davils.kiro.application.addon.navigation.window.WindowOrigin
import com.davils.kiro.application.addon.navigation.window.WindowPlatform
import com.davils.kiro.application.addon.navigation.workspace.internal.DestinationDirectory

internal class WindowEnvironment(
    val pages: RouterEnvironment,
    val kinds: KindLookup = KindLookup { _ -> true },
    val main: WindowKind<*>? = null,
    val platform: WindowPlatform = WindowPlatform.MULTIPLE,
    val pipeline: WindowPipeline = WindowPipeline.DIRECT,
    val observer: WindowObserver = WindowObserver.NONE,
    val exit: suspend () -> Unit = {},
    val closingLast: () -> Unit = {},
    val conditions: List<RedirectCondition> = emptyList(),
    val directory: DestinationDirectory = DestinationDirectory.EMPTY,
) {
    fun targetOf(kind: WindowKind<*>, route: Route): Target? {
        val lookup = WindowDestinations(base = pages.destinations, kind = kind)
        return lookup.targetOf(route)
    }

    fun isMain(kind: WindowKind<*>): Boolean = main == null || kind === main

    fun isOverParent(kind: WindowKind<*>): Boolean = when (kind.origin) {
        WindowOrigin.Automatic -> !isMain(kind)
        WindowOrigin.Parent -> true
        WindowOrigin.State -> false
    }

    fun isKept(kind: WindowKind<*>): Boolean = when (kind.memory) {
        WindowMemory.Automatic -> isMain(kind)
        WindowMemory.Keep, WindowMemory.Size -> true
        WindowMemory.Forget -> false
    }
}
