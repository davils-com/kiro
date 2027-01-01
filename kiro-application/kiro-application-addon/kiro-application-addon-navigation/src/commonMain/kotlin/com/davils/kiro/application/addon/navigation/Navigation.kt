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

package com.davils.kiro.application.addon.navigation

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.core.health.HealthStatus
import com.davils.kiro.application.addon.navigation.internal.KeptState
import com.davils.kiro.application.addon.navigation.internal.RouterImpl
import com.davils.kiro.application.addon.navigation.theme.internal.ThemeShelf
import com.davils.kiro.application.addon.shortcut.Shortcuts
import com.davils.kiro.application.core.ui.ApplicationInterfaces
import kotlinx.coroutines.flow.MutableStateFlow

private const val ID: String = "com.davils.kiro.navigation"

/**
 * The navigation of a Kaddon host, configured by [NavigationBuilder] and installed with `install(Navigation) { … }`;
 * its id is `com.davils.kiro.navigation`. Its instance is the [Router].
 *
 * The addon declares the extension points [Destinations], [WindowKinds], [MenuEntries] and [Themes], through which
 * other addons add to the navigation while they run, and the pipelines of [NavigationPipelines], which other addons
 * intercept. Every navigation and every window runs through them. When the host started, the addon restores the
 * snapshot of its store, or opens a window of the first kind when nothing was restored. It reports on the topic of
 * [NavigationEvent], to the meters `kiro.navigation.requests`, `kiro.navigation.guard.duration`,
 * `kiro.navigation.windows.open` and `kiro.navigation.stack.depth`, in the spans `kiro.navigation.navigate` and
 * `kiro.navigation.window` and to the logger of the addon, and never shows a route, a link or a title.
 *
 * With a [NavigationBuilder.ui] the addon shows the application as well: `run()` of the application opens its windows
 * on the desktop or in the browser and ends when the shutdown ended. On the desktop it declares two more extension
 * points then, `StartScreens` for what shows during the start and `ApplicationParts` for what shows next to the
 * windows.
 *
 * Code of the application that fails inside the navigation, such as a guard, a controller, a close handler, a menu
 * action, a title, a badge or the snapshot store, is contained: the navigation fails closed and goes on. What it threw
 * is reported to the failure handler of the host with an origin of the kind `navigation`, so it reaches the crash
 * reports and, when it is classified as fatal, shuts the host down; what ran out of its time is logged only.
 *
 * When the addon stops, it saves a snapshot of the open windows, or of the windows the user closed last when none is
 * open, such as after the last window closed the application, and closes every window by force with
 * [com.davils.kiro.application.addon.navigation.guard.LeaveReason.Exit]. When the last window of a kind with
 * [com.davils.kiro.application.addon.navigation.window.LastWindowPolicy.Exit] closes, the host shuts down. Its health
 * is down while a window kind, the fallback or a menu refers to a destination that is no longer there.
 *
 * @since 1.0.0
 */
public val Navigation: Addon<NavigationBuilder, NavigationConfiguration, Router> =
    createAddon(id = ID, configuration = ::NavigationBuilder) {
        val settings = configuration
        val destinations = declare(Destinations)
        val kinds = declare(WindowKinds)
        val menus = declare(MenuEntries)
        val kept = KeptState(
            stores = declare(SnapshotStores),
            appearances = declare(Appearances),
            themes = ThemeShelf(stores = declare(ThemeStores), given = declare(Themes)),
        )
        val navigation = declare(NavigationPipelines.NAVIGATION)
        val windows = declare(NavigationPipelines.WINDOW)
        val shortcuts = optional(Shortcuts)
        val running = MutableStateFlow<RouterImpl?>(null)
        intercept(NavigationPipelines.NAVIGATION, NavigationPipelines.NAVIGATE) { _ ->
            val exchange = context
            if (exchange.denial == null) exchange.result = exchange.proceed()
        }
        intercept(NavigationPipelines.WINDOW, NavigationPipelines.OPEN) { _ ->
            val exchange = context
            if (exchange.denial == null) exchange.result = exchange.proceed()
        }
        settings.ui?.let { ui ->
            val shown = ui.platform.present(setup = this, configuration = ui, kept = kept)
            extend(ApplicationInterfaces, shown)
        }
        health { _ -> running.value?.health() ?: HealthStatus.Down }
        start {
            val router = RouterImpl(
                context = this,
                configuration = settings,
                navigation = navigation,
                window = windows,
                kept = kept,
                shortcuts = { shortcuts.get() },
            )
            router.follow(destinations = destinations, kinds = kinds, menus = menus)
            running.value = router
            router
        }
        started {
            running.value?.bind()
            running.value?.opening()
        }
        stop { _ ->
            val router = running.value
            running.value = null
            router?.close()
        }
    }
