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

package com.davils.kiro.application.addon.instance.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.instance.config.internal.InstanceConnector

/**
 * The prefix of the environment variables that override the settings of the instance.
 *
 * @since 1.0.0
 */
public const val DEFAULT_ENVIRONMENT_PREFIX: String = "INSTANCE"

/**
 * Lets an administrator steer the addon `Instance` through the configuration `instance`, at `config://instance.yaml`,
 * or at `config://instance/instance.yaml` when the application declares profiles, with the layers of the addon Config:
 * the defaults, the shared defaults, the text of the user, profiles, the environment and the policy, which wins and
 * lies at `policy://instance.yaml` or `policy://instance/instance.yaml` by the same rule.
 *
 * ```yaml
 * mode: single
 * forwarding: disabled
 * schemes: [myapp]
 * limits:
 *   frameBytes: 16384
 *   arguments: 32
 *   files: 8
 *   links: 4
 *   forwardsPerSecond: 2
 * ```
 *
 * `mode` is `single` or `multiple` and replaces the mode of the application; `multiple` elects nothing. `forwarding`
 * is `enabled` or `disabled`; a disabled one opens no local server, and a later start ends without handing anything
 * over. `schemes` keeps only those schemes of the application that it names. Each limit may only be as strict as or
 * stricter than the one of `Limits`: `frameBytes` from 1024 to 65536, `arguments` up to 256, `files` up to 64, `links`
 * up to 16 and `forwardsPerSecond` from 1 to 10. Every setting applies when the application starts. A text that is not
 * valid or has an unknown key refuses the start.
 *
 * `Instance` has to be installed. It starts before `Config` and reads these settings on its own, so that a later start
 * hands over before any configuration is opened.
 *
 * @param environmentPrefix the prefix of the environment variables that override the settings, or `null` for none.
 * @throws IllegalStateException if the builder was already built.
 * @since 1.0.0
 */
public fun ConfigBuilder.instance(environmentPrefix: String? = DEFAULT_ENVIRONMENT_PREFIX) {
    connect(InstanceConnector(environmentPrefix))
}
