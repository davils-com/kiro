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

package com.davils.kiro.application.addon.navigation.workspace.area.internal

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.davils.kiro.application.addon.navigation.outlet.Outlet
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalIsEmbedded
import com.davils.kiro.application.addon.navigation.workspace.Workspace
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.application.addon.navigation.workspace.internal.WorkspaceImpl

@Composable
internal fun ViewContent(
    view: WorkspaceView,
    workspace: Workspace,
    isFocusMoved: Boolean,
    placeholder: @Composable (WorkspaceView) -> Unit,
) {
    val state by view.state.collectAsState()
    when (val found = state) {
        is WorkspaceViewState.Open -> {
            Traced(view = view.id, trace = (workspace as? WorkspaceImpl)?.trace) { modifier ->
                CompositionLocalProvider(LocalIsEmbedded provides true) {
                    Outlet(pages = found.pages, modifier = modifier.fillMaxSize(), isFocusMoved = isFocusMoved)
                }
            }
        }

        is WorkspaceViewState.Waiting, WorkspaceViewState.Missing, is WorkspaceViewState.Refused,
        is WorkspaceViewState.Failed, WorkspaceViewState.Closed,
        -> {
            placeholder(view)
        }
    }
}

@Composable
internal fun ForgottenViews(workspace: Workspace, views: List<WorkspaceView>) {
    views.forEach { view ->
        key(view.id) {
            val state by view.state.collectAsState()
            val isMissing = state == WorkspaceViewState.Missing
            LaunchedEffect(isMissing) { if (isMissing) workspace.dock.forget(view.id) }
        }
    }
}
