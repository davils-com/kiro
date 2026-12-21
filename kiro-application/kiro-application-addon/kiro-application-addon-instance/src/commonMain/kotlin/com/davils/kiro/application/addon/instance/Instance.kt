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

package com.davils.kiro.application.addon.instance

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.instance.config.internal.policyOf
import com.davils.kiro.application.addon.instance.internal.InstanceSession
import com.davils.kiro.application.addon.instance.internal.systemPlatform
import com.davils.kiro.application.core.activation.Activations
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.instance"

private val APPLICATION: AddonId = AddonId("com.davils.kiro.application")

/**
 * One instance of an application per user, host and installation, configured by [InstanceBuilder] and installed next
 * to `FileSystem` and `Config` with `install(Instance)`; its id is `com.davils.kiro.instance`. Its instance is the
 * [InstanceState].
 *
 * The instance that holds the lock `state://instance/instance.lock` runs the application. It hands the declared
 * arguments, the absolute files and the links of allowed schemes of its own start to the activations of the
 * application, as `Launch`, or as `Autostart` with [Limits.AUTOSTART_ARGUMENT], and opens a local server: a Unix
 * domain socket or a named pipe of Windows that only the same user reaches. A later start finds the lock taken,
 * connects to that server, hands over its own arguments, files and links and ends with the conclusion
 * `instance.handoff`, before any job runs and before any window shows. Its start fails closed with a
 * [HandoffException] when the running instance does not answer within `handoffTimeout`, refuses what came or speaks
 * another protocol, or when the lock cannot be taken; it never becomes a second running instance.
 *
 * - **Everything that comes over the connection is hostile.** A message is read only up to [Limits.MAX_FRAME_BYTES],
 *   within [Limits.READ_DEADLINE], from at most [Limits.MAX_CONNECTIONS] connections at once and at most
 *   [Limits.MAX_FORWARDS_PER_SECOND] times a second. Only declared arguments, absolute normalized files and links of
 *   the allowed schemes without a user pass; anything else refuses the handoff with a [ForwardRejection].
 * - **Another user never gets in.** The server admits only processes of the same user, and a later start talks only
 *   to a server of the same user, so neither a process of another user nor a squatted socket or pipe sees anything.
 *   A start under another user, such as an elevated one, is a separate instance by construction.
 * - **The administrator wins.** With `install(Config) { instance() }` the policy may switch the mode, disable the
 *   forwarding, allow fewer schemes and make every limit stricter.
 * - **What its start opens, its stop closes**: the server, its connections and the lock.
 * - **Nothing leaks.** Records, events and `toString` show roles, counts and codes, never an argument, a file, a
 *   link or the token of the desktop.
 *
 * In the browser the first tab leads through a Web Lock and a later tab hands its address over a `BroadcastChannel`
 * with the same checks; it stays open as [InstanceRole.Secondary] instead of ending.
 *
 * @since 1.0.0
 */
public val Instance: Addon<InstanceBuilder, InstanceConfiguration, InstanceState> =
    createAddon(id = ID, configuration = ::InstanceBuilder) {
        val settings = configuration
        val files = requires(FileSystem)
        val configs = requires(Config)
        val activations = requires(APPLICATION, Activations::class)
        val running = MutableStateFlow<InstanceSession?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val session = InstanceSession(
                context = this,
                configuration = settings,
                platform = settings.platform ?: systemPlatform(),
                files = files.get(),
                activations = activations.get(),
                policy = policyOf(configs.get()),
            )
            running.value = session
            session.start()
        }
        stop { _ ->
            val session = running.value
            running.value = null
            session?.close()
        }
    }
