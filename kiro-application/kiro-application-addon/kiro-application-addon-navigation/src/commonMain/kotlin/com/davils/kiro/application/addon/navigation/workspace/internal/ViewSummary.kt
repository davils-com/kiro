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

package com.davils.kiro.application.addon.navigation.workspace.internal

import com.davils.kiro.application.addon.navigation.workspace.ViewChange
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState

internal class ViewSummary(val id: String, val destination: String, val change: ViewChange) {
    override fun toString(): String = "ViewSummary($id, $destination, $change)"
}

internal val WorkspaceViewState.change: ViewChange
    get() = when (this) {
        is WorkspaceViewState.Waiting -> ViewChange.Waiting
        is WorkspaceViewState.Open -> ViewChange.Opened
        WorkspaceViewState.Missing -> ViewChange.Missing
        is WorkspaceViewState.Refused -> ViewChange.Refused
        is WorkspaceViewState.Failed -> ViewChange.Failed
        WorkspaceViewState.Closed -> ViewChange.Closed
    }
