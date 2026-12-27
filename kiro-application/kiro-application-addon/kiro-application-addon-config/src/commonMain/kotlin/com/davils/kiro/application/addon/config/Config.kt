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

package com.davils.kiro.application.addon.config

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.config.internal.ConfigSession
import com.davils.kiro.application.addon.filesystem.FileSystem

private const val ID: String = "com.davils.kiro.config"

/**
 * The configurations of an application, which konfig keeps, configured by [ConfigBuilder] and installed next to
 * `FileSystem` with `install(Config) { … }`; its id is `com.davils.kiro.config`.
 *
 * A configuration is a definition of konfig that the application declares with [ConfigBuilder.configuration] or that
 * another addon contributes through [Configurations]. What Kiro has itself, such as its logging or its appearance, is
 * made configurable in the same block, each on its own, by the functions that the modules of Kiro add to the builder.
 *
 * - **Layers.** A value comes from the defaults, then the defaults an administrator shares with every user, the text of
 *   the user, the environment and last the policy an administrator enforces, which nothing changes. In each of the
 *   texts the active profiles lie above the main one.
 * - **Places.** A configuration of one text lies at the root of `config://`, such as `appearance.yaml`; one that
 *   may have several, because it has profiles, lies in a directory of its own, such as `server/server.yaml` and
 *   `server/server.production.yaml`. When that changes, the text of the user moves along; when both are there, the
 *   application does not start.
 * - **Places of an administrator.** The shared defaults and the policy have the same names below `system://` and
 *   `policy://`, such as `policy://server/server.yaml` for a configuration with profiles. One at the place the
 *   configuration has with or without profiles, whichever is not its own, applies and is enforced all the same, but the
 *   health is [degraded][com.davils.kaddon.core.health.HealthStatus.Degraded] and the log names the right place. Two
 *   different ones refuse the start, two equal ones prepare an update.
 * - **Live.** A change of a text shows at once in the value of its configuration. A text that is not valid keeps the
 *   last good value, which the log and the health tell.
 * - **Start.** A text that is not valid refuses the start, unless the configuration falls back to its defaults; a
 *   policy that is not valid always refuses it.
 *
 * The instance is [Configs].
 *
 * @since 1.0.0
 */
public val Config: Addon<ConfigBuilder, ConfigConfiguration, Configs> =
    createAddon(id = ID, configuration = ::ConfigBuilder) {
        val files = requires(FileSystem)
        val contributed = declare(Configurations)
        val connectors = configuration.connectors
        val session = ConfigSession(configuration = configuration, contributed = contributed)
        connectors.forEach { connector -> with(connector) { declare() } }
        health { _ -> session.health() }
        start { session.open(context = this, files = files.get()) }
        stop { _ -> session.close() }
    }
