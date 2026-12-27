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

package com.davils.kiro.application.addon.system.internal

import com.davils.kiro.application.addon.system.Connectivity
import com.davils.kiro.application.addon.system.SystemCapability
import kotlin.time.Duration
import kotlin.time.TimeMark

internal sealed interface Signal {
    val release: (() -> Unit)? get() = null

    class Suspending(val deadline: Duration?, override val release: () -> Unit) : Signal

    object Resumed : Signal

    class Locked(val isLocked: Boolean) : Signal

    class Active(val isActive: Boolean) : Signal

    class Network(val connectivity: Connectivity, val isMetered: Boolean?) : Signal

    object ClockChanged : Signal

    class Zone(val id: String) : Signal

    class Locale(val reading: LocaleReading) : Signal

    class Shutdown(override val release: () -> Unit) : Signal

    class Source(val isReachable: Boolean) : OfSource

    object Capabilities : OfSource

    class Unavailable(val capability: SystemCapability, val cause: Throwable?) : OfSource

    sealed interface OfSource : Signal

    object Tick : Signal

    class Check(val detected: TimeMark, val isResume: Boolean) : Signal
}
