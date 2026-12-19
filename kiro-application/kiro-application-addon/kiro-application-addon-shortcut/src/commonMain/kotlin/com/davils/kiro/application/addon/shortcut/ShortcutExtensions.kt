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

package com.davils.kiro.application.addon.shortcut

import com.davils.kaddon.core.extension.Cardinality
import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kiro.application.addon.shortcut.action.ShortcutAction
import com.davils.kiro.application.addon.shortcut.keymap.ShortcutStore

/**
 * The extension point through which other addons contribute actions, live as they are loaded and unloaded.
 *
 * @since 1.0.0
 */
public val ShortcutActions: ExtensionPoint<ShortcutAction> =
    extensionPoint(name = "kiro.shortcuts.actions") { key { action -> action.id } }

/**
 * The extension point through which other addons contribute actions of the whole application together with what they
 * do.
 *
 * @since 1.0.0
 */
public val ShortcutHandlings: ExtensionPoint<ShortcutHandling> =
    extensionPoint(name = "kiro.shortcuts.handlings") { key { handling -> handling.action.id } }

/**
 * The extension point for the one place that keeps the changed bindings, which `shortcuts()` of the configuration
 * fills. Without it they are forgotten when the application ends.
 *
 * @since 1.0.0
 */
public val ShortcutStores: ExtensionPoint<ShortcutStore> =
    extensionPoint(name = "kiro.shortcuts.stores") { cardinality = Cardinality.Single }
