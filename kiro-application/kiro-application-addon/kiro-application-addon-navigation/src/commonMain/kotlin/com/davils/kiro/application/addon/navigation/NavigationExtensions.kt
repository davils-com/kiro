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

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kiro.application.addon.navigation.appearance.AppearanceState
import com.davils.kiro.application.addon.navigation.menu.Menu
import com.davils.kiro.application.addon.navigation.route.Destination
import com.davils.kiro.application.addon.navigation.state.SnapshotStore
import com.davils.kiro.application.addon.navigation.theme.ThemeEntry
import com.davils.kiro.application.addon.navigation.theme.ThemeStore
import com.davils.kiro.application.addon.navigation.window.WindowKind

/**
 * The destinations other addons add to the navigation, `kiro.navigation.destinations`, keyed by their ids. When the
 * addon that added a destination unloads, every entry of it closes with
 * [com.davils.kiro.application.addon.navigation.guard.LeaveReason.Withdrawn].
 *
 * @since 1.0.0
 */
public val Destinations: ExtensionPoint<Destination<*, *>> =
    extensionPoint(name = "kiro.navigation.destinations") { key { destination -> destination.id } }

/**
 * The window kinds other addons add to the navigation, `kiro.navigation.window-kinds`, keyed by their ids. When the
 * addon that added a kind unloads, every window of it closes by force.
 *
 * @since 1.0.0
 */
public val WindowKinds: ExtensionPoint<WindowKind<*>> =
    extensionPoint(name = "kiro.navigation.window-kinds") { key { kind -> kind.id } }

/**
 * The menus other addons add to the navigation, `kiro.navigation.menu-entries`; a menu with the key of another is
 * shown after it as part of the same menu.
 *
 * @since 1.0.0
 */
public val MenuEntries: ExtensionPoint<Menu> = extensionPoint(name = "kiro.navigation.menu-entries")

/**
 * The extension point through which an addon keeps the snapshot of the windows, as `windows` does in the block of
 * `Config`. It takes one [SnapshotStore], which goes before the one of [NavigationBuilder.snapshots]; a second one is
 * refused.
 *
 * @since 1.0.0
 */
public val SnapshotStores: ExtensionPoint<SnapshotStore> =
    extensionPoint(name = "kiro.navigation.snapshot-stores") { cardinality = Cardinality.Single }

/**
 * The extension point through which an addon keeps the appearance of the application, as `appearance` does in the block
 * of `Config`. It takes one [AppearanceState]; a second one is refused. Without one the appearance is forgotten when
 * the application ends.
 *
 * @since 1.0.0
 */
public val Appearances: ExtensionPoint<AppearanceState> =
    extensionPoint(name = "kiro.navigation.appearances") { cardinality = Cardinality.Single }

/**
 * The themes other addons add to those a user can choose, `kiro.navigation.themes`, keyed by their ids. When the addon
 * that added a theme unloads, the theme of Kiro takes its place until it comes back.
 *
 * @since 1.0.0
 */
public val Themes: ExtensionPoint<ThemeEntry> =
    extensionPoint(name = "kiro.navigation.themes") { key { entry -> entry.id } }

/**
 * The extension point through which an addon keeps the themes of the user, as `appearance` does in the block of
 * `Config`. It takes one [ThemeStore]; a second one is refused. Without one a theme is forgotten when the application
 * ends.
 *
 * @since 1.0.0
 */
public val ThemeStores: ExtensionPoint<ThemeStore> =
    extensionPoint(name = "kiro.navigation.theme-stores") { cardinality = Cardinality.Single }
