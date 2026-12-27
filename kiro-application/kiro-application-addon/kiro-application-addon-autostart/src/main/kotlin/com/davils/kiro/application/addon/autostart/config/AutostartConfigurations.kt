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

package com.davils.kiro.application.addon.autostart.config

import com.davils.kiro.application.addon.autostart.config.internal.AutostartConnector
import com.davils.kiro.application.addon.config.ConfigBuilder

/**
 * Keeps the wish of the user for the addon `Autostart` and lets an administrator decide it, through the configuration
 * `autostart` with the layers of the addon Config: the text of the user at `config://autostart.yaml`, in which
 * `enable` and `disable` write `wish`, and the policy at `policy://autostart.yaml`, which wins. When the application
 * declares profiles, both lie in a directory `autostart`.
 *
 * ```yaml
 * enabled: true
 * locked: true
 * ```
 *
 * `enabled` in the policy sets the autostart and refuses every change of the user to the opposite; anywhere else it
 * counts as a wish. `locked` counts only in the policy and refuses every change of the user. `wish` is the wish of the
 * user, below the policy. A text that is not valid or has an unknown key refuses the
 * start, or while the application runs keeps the last good settings. The autostart follows a change at once. When the
 * addon Config is unloaded the last settings stay in force and the user can no longer change the autostart.
 *
 * @throws IllegalStateException if the builder was already built.
 * @since 1.0.0
 */
public fun ConfigBuilder.autostart() {
    connect(AutostartConnector())
}
