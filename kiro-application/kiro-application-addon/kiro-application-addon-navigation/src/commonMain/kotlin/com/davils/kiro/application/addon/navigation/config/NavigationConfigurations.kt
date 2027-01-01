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

package com.davils.kiro.application.addon.navigation.config

import com.davils.kiro.application.addon.config.ConfigBuilder
import com.davils.kiro.application.addon.navigation.appearance.Appearance
import com.davils.kiro.application.addon.navigation.config.internal.AppearanceConnector
import com.davils.kiro.application.addon.navigation.config.internal.WindowsConnector

/**
 * Keeps the appearance of the application, at most once, in `appearance.yaml`: light, dark or as the system, the scales
 * of the texts and of the whole interface, the contrast and reduced motion. A change in the application is written to
 * the text, and a change of the text shows at once.
 *
 * The application installs the addon `Navigation` with a `ui`. The text has no profiles and lies at the root of
 * `config://`. One that is not valid never keeps the application from starting: the defaults apply, the health is
 * degraded and the text stays as it is until it is repaired. An administrator enforces a value with the same text in
 * the policy; `AppearanceState.enforcement` tells a switch for it to be disabled.
 *
 * The themes a person makes lie next to it, one file each, such as `themes/night-meadow.yaml` with [ThemeSettings].
 * They follow the folder like every other configuration, and a file that is not valid is left out and told in
 * [com.davils.kiro.application.addon.config.Configs.faults]. An administrator hands out themes in the same folder of
 * the policy and forbids those of the user with `ownThemes: false`.
 *
 * @param defaults the appearance where no text sets one.
 * @param themes the folder of the themes, or `null` for an application whose themes are not kept.
 * @since 1.0.0
 */
public fun ConfigBuilder.appearance(defaults: Appearance = Appearance(), themes: String? = "themes") {
    connect(AppearanceConnector(defaults = defaults, themes = themes))
}

/**
 * Keeps the open windows, their pages and their places between two starts, at most once, in `state://windows.snapshot`.
 *
 * The application installs the addon `Navigation`; the snapshot goes before one of its `snapshots(store)`. One that
 * cannot be read is refused by the navigation, which then opens its first window.
 *
 * It is written when the application stops or the router is told to save, so a process that is killed leaves the one
 * before. Closing a tab of the browser stops nothing; there the address brings the page back.
 *
 * @since 1.0.0
 */
public fun ConfigBuilder.windows() {
    connect(WindowsConnector())
}
