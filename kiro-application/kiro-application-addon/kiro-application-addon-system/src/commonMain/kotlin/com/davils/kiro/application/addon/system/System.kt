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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.system.internal.SystemOverlays
import com.davils.kiro.application.addon.system.internal.SystemSessionImpl
import com.davils.kiro.application.addon.system.internal.systemPlatform
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.system"

/**
 * The operating system or the browser an application runs on, configured by [SystemBuilder] and installed with
 * `install(System)`; its id is `com.davils.kiro.system`. Its instance is the [SystemSession].
 *
 * The addon tells what the system does as [SystemEvent]s: sleep and wake, the lock of the screen and of the session,
 * the network, jumps of the clock, the time zone, the locale and a pending shutdown. A zone and a locale are read from
 * the system itself and handed out as values; the defaults of the JVM are never changed.
 *
 * - **No silent gaps.** What the platform cannot tell or do is missing from [SystemSession.capabilities] and logged
 *   once at the start. A detector samples the clock of the application against its monotonic time source on every
 *   platform and reports a jump or a sleep the system did not tell; when the system claims to tell it and stays silent,
 *   the health degrades.
 * - **Inhibitors are denied by default.** An inhibitor of a kind that neither the application through [SystemBuilder]
 *   nor the settings of an administrator allow is refused. Every inhibitor has a reason code and a timeout of at most
 *   the policy, and ends when it is closed, when the timeout passes, when the settings no longer allow it, when the
 *   addon stops and when the process ends. Grants, ends and refusals are audited on [SystemAudit.TOPIC] and in the log.
 * - **Work before a sleep is bounded.** The [SuspendTask]s that addons contribute run within their budget and the
 *   deadline of the system; then the sleep is let go and an overrun is audited.
 * - **A pending shutdown starts the shutdown of the application**, so that it drains in time; where the system lets an
 *   application ask for time, the addon asks for at most [Limits.SHUTDOWN_HOLD].
 * - **Everything the system hands over is untrusted.** Names are bounded by [Limits], a signal of D-Bus counts only
 *   from the owner of its service, and the log shows kinds, codes and counts, never a zone, a language or a reason as
 *   text.
 *
 * @since 1.0.0
 */
public val System: Addon<SystemBuilder, SystemConfiguration, SystemSession> =
    createAddon(id = ID, configuration = ::SystemBuilder) {
        val settings = configuration
        val tasks = declare(SuspendTasks)
        val overlays = declare(SystemOverlays)
        val running = MutableStateFlow<SystemSessionImpl?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val session = SystemSessionImpl(
                context = this,
                configuration = settings,
                platform = settings.platform ?: systemPlatform(),
                tasks = tasks,
                overlays = overlays,
            )
            running.value = session
            session.open()
            session
        }
        stop { _ ->
            val session = running.value
            running.value = null
            session?.close()
        }
    }
