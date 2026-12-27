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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kiro.application.addon.autostart.AutostartState

internal object Readings {
    fun stateOf(reading: Reading): AutostartState = when (reading) {
        Reading.Absent, Reading.Foreign, Reading.Unknown -> AutostartState.Disabled
        Reading.Ours, Reading.Stale, Reading.Unconfirmed -> AutostartState.Enabled
        Reading.DisabledByUser -> AutostartState.DisabledByUser
        Reading.AwaitingApproval -> AutostartState.AwaitingApproval
        Reading.Managed -> AutostartState.Managed
        is Reading.Failed -> AutostartState.Broken(reading.failure)
        is Reading.Unsupported -> AutostartState.Unsupported(reading.reason)
    }
}
