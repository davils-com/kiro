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

package com.davils.kiro.application.addon.navigation.outlet.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.davils.kiro.application.addon.navigation.guard.LeaveConfirmation
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.shortcut.dispatch.KeyCover

@Composable
internal fun Questioned(
    confirmation: LeaveConfirmation,
    leaveDialog: @Composable (LeaveRequest?, LeaveConfirmation) -> Unit,
    isAskedHere: (LeaveRequest) -> Boolean = { _ -> true },
    content: @Composable () -> Unit,
) {
    val isHosted = LocalHostedConfirmation.current === confirmation
    CompositionLocalProvider(LocalHostedConfirmation provides confirmation, content = content)
    if (isHosted) return
    val pending by confirmation.pending.collectAsState()
    val request = pending?.takeIf(isAskedHere)
    if (request != null) KeyCover()
    leaveDialog(request, confirmation)
}
