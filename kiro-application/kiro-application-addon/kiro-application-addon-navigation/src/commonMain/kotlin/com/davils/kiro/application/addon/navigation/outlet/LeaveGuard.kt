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

package com.davils.kiro.application.addon.navigation.outlet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import com.davils.kiro.application.addon.navigation.guard.LeaveDecision
import com.davils.kiro.application.addon.navigation.guard.LeaveRequest
import com.davils.kiro.application.addon.navigation.outlet.internal.ComposedGuard
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalEntry
import com.davils.kiro.application.addon.navigation.outlet.internal.LocalParkedGuards

/**
 * Guards the entry an [Outlet] shows around this composable while [isEnabled]: before the entry closes, whether by
 * navigation, back, the close of its window or the exit of the application, [onLeave] decides whether it may. The
 * guard is registered through the `EntryContext` of the entry and withdrawn when this composable leaves the
 * composition or [isEnabled] turns `false`; it runs under the leave timeout of the navigation, and a failure or a
 * timeout keeps the entry open.
 *
 * ```
 * LeaveGuard(isEnabled = form.isDirty)
 * ```
 *
 * @param isEnabled whether the entry is guarded.
 * @param isAskedWhenCovered whether the entry is also guarded before another page is shown over it.
 * @param onLeave decides on a request; by default it asks the `LeaveConfirmation` of the page router of the entry,
 *   which the outlet shows as a [LeaveDialog].
 * @throws IllegalStateException when used outside an outlet, or when the entry holds the most leave guards it may.
 * @since 1.0.0
 */
@Composable
public fun LeaveGuard(
    isEnabled: Boolean = true,
    isAskedWhenCovered: Boolean = false,
    onLeave: (suspend (request: LeaveRequest) -> LeaveDecision)? = null,
) {
    val entry = checkNotNull(LocalEntry.current) { "A leave guard needs the entry of an outlet" }
    val parked = LocalParkedGuards.current
    val decide = rememberUpdatedState(onLeave)
    DisposableEffect(key1 = entry, key2 = isEnabled, key3 = isAskedWhenCovered) {
        val guard = ComposedGuard(entry = entry, isAskedWhenCovered = isAskedWhenCovered, decide = decide)
        val handle = guard.takeIf { isEnabled }?.register()
        onDispose { handle?.let { found -> parked?.park(found) ?: found.dispose() } }
    }
}
