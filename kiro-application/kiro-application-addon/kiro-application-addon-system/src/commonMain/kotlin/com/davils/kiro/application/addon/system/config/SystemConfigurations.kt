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

package com.davils.kiro.application.addon.system.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.system.config.internal.SystemConnector

/**
 * The prefix of the environment variables that override the settings of the system addon.
 *
 * @since 1.0.0
 */
public const val DEFAULT_ENVIRONMENT_PREFIX: String = "SYSTEM"

/**
 * Lets an administrator steer the addon `System` through the configuration `system`, at `config://system.yaml`, or at
 * `config://system/system.yaml` when the application declares profiles, with the layers of the addon Config: the
 * defaults, the shared defaults, the text of the user, profiles, the environment and the policy, which wins and lies
 * at `policy://system.yaml` or `policy://system/system.yaml` by the same rule.
 *
 * ```yaml
 * inhibit:
 *   allowed: [sleep, idle, shutdown, display]
 *   maxDuration: 2h
 * detector:
 *   interval: 2s
 *   tolerance: 2s
 * events:
 *   network: false
 * ```
 *
 * `inhibit.allowed` names the kinds of inhibitors that may be held and replaces those of the application; an empty
 * list allows none. Without it the kinds of the application apply, and the application allows none unless it names
 * them, so inhibitors are denied by default. `inhibit.maxDuration` may only shorten the longest inhibitor. A kind that
 * is no longer allowed ends the inhibitors of that kind at once, and a shorter `maxDuration` shortens those that are
 * held. `detector` sets the interval from 100ms to 1m and the tolerance from 100ms to 10m of the detector. `events`
 * switches the kinds `power`, `session`, `network`, `clock`, `timeZone`, `locale` and `shutdown` on and off. Every
 * setting applies while the application runs. Until the settings are read, an inhibitor waits up to five seconds and is
 * then refused. A text that is not valid or has an unknown key refuses the start, or while the application runs keeps
 * the last good settings. When the addon Config is unloaded the last settings stay in force.
 *
 * @param environmentPrefix the prefix of the environment variables that override the settings, or `null` for none.
 * @throws IllegalStateException if the builder was already built.
 * @since 1.0.0
 */
public fun ConfigBuilder.system(environmentPrefix: String? = DEFAULT_ENVIRONMENT_PREFIX) {
    connect(SystemConnector(environmentPrefix))
}
