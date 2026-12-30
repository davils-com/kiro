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

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.stack.internal.NavigationObserver
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.internal.ViewSummary

internal interface WindowObserver {
    fun opened(window: WindowHandle, count: Int) = Unit

    fun closed(window: WindowHandle, reason: LeaveReason, count: Int) = Unit

    fun viewChanged(window: WindowHandle, view: ViewSummary) = Unit

    fun viewDenied(window: WindowHandle, destination: String, denial: Denial) = Unit

    fun storeFailed(operation: String, cause: Throwable?) = Unit

    fun refused(refusal: SnapshotRefusal) = Unit

    fun externalFailed(destination: Destination<*, *>, cause: Throwable) = Unit

    fun pagesOf(window: WindowHandle, base: NavigationObserver): NavigationObserver = base

    companion object {
        val NONE: WindowObserver = object : WindowObserver {}
    }
}
