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

package com.davils.kiro.application.addon.navigation.fixture

import com.davils.kiro.application.addon.navigation.guard.Denial
import com.davils.kiro.application.addon.navigation.guard.LeaveReason
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.internal.WindowObserver
import com.davils.kiro.application.addon.navigation.workspace.internal.ViewSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

internal class WindowLog : WindowObserver {
    val opened: MutableStateFlow<List<WindowHandle>> = MutableStateFlow(emptyList())
    val closed: MutableStateFlow<List<Pair<WindowHandle, LeaveReason>>> = MutableStateFlow(emptyList())

    val views: MutableStateFlow<List<ViewSummary>> = MutableStateFlow(emptyList())
    val denied: MutableStateFlow<List<Denial>> = MutableStateFlow(emptyList())
    val failures: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val refusals: MutableStateFlow<List<SnapshotRefusal>> = MutableStateFlow(emptyList())

    override fun viewChanged(window: WindowHandle, view: ViewSummary) {
        views.update { found -> found + view }
    }

    override fun viewDenied(window: WindowHandle, destination: String, denial: Denial) {
        denied.update { found -> found + denial }
    }

    override fun storeFailed(operation: String, cause: Throwable?) {
        failures.update { found -> found + operation }
    }

    override fun refused(refusal: SnapshotRefusal) {
        refusals.update { found -> found + refusal }
    }

    override fun opened(window: WindowHandle, count: Int) {
        opened.update { found -> found + window }
    }

    override fun closed(window: WindowHandle, reason: LeaveReason, count: Int) {
        closed.update { found -> found + (window to reason) }
    }
}
