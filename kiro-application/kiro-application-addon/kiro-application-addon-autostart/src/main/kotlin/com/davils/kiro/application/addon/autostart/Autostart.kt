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

package com.davils.kiro.application.addon.autostart

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.autostart.internal.AutostartOverlays
import com.davils.kiro.application.addon.autostart.internal.AutostartSession
import com.davils.kiro.application.addon.autostart.internal.NativePlatforms
import com.davils.kiro.application.addon.filesystem.FileSystem
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.autostart"

/**
 * The autostart of a desktop application at the login of the user, configured by [AutostartBuilder] and installed
 * next to `FileSystem` and `Config` with `install(Autostart)` and `install(Config) { autostart() }`; its id is
 * `com.davils.kiro.autostart`. Its instance is the [AutostartControl].
 *
 * - **The policy wins.** The autostart is what the policy of an administrator in `policy://autostart.yaml` says,
 *   else the wish of the user that [AutostartControl.enable] and [AutostartControl.disable] keep in
 *   `config://autostart.yaml`, else `isEnabledByDefault`. When the application declares profiles, both lie in a
 *   directory `autostart`. A policy with `locked: true` refuses every change of the
 *   user.
 * - **The entry follows the wish.** At the start, once every addon started, and at every change of the settings the
 *   addon reads the entry of the system and writes or removes it when it differs, published as
 *   [AutostartEvent.Repaired]. An entry that points to another program is replaced or removed and audited as
 *   [AutostartEvent.Tampered].
 * - **It starts only what is trusted.** The entry starts the `launcher` with `--kiro-autostart`, which `Instance` turns
 *   into an activation of the kind `Autostart`. The login item of a signed bundle on macOS 13 or later cannot carry
 *   that argument, so a start through it is a `Launch`. A launcher that is missing, that is no file or bundle or that
 *   lies below the temporary directory or the downloads of the user is never written.
 * - **The user of the system is respected.** An entry the user turned off in the system stays off unless the policy
 *   enables the autostart, and one an administrator manages is left alone.
 * - **No silent gaps.** What a platform cannot do is [AutostartState.Unsupported] with its reason, a failure is
 *   [AutostartState.Broken] and degrades the health, and the log and the events show states and codes only, never a
 *   path or a command line.
 *
 * The entries are written through the file system of the addon `FileSystem` below `autostart://` only.
 *
 * @since 1.0.0
 */
public val Autostart: Addon<AutostartBuilder, AutostartConfiguration, AutostartControl> =
    createAddon(id = ID, configuration = ::AutostartBuilder) {
        val settings = configuration
        val files = requires(FileSystem)
        val overlays = declare(AutostartOverlays)
        val running = MutableStateFlow<AutostartSession?>(null)
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val session = AutostartSession(
                context = this,
                configuration = settings,
                platform = settings.platform ?: NativePlatforms.current(),
                overlays = overlays,
            )
            session.open(files.get())
            running.value = session
            session
        }
        started { running.value?.begin() }
        stop { _ -> running.value = null }
    }
