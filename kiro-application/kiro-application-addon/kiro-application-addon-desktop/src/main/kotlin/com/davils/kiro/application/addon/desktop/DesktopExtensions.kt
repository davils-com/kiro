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

package com.davils.kiro.application.addon.desktop

import com.davils.kaddon.core.extension.ExtensionPoint
import com.davils.kaddon.core.extension.extensionPoint
import com.davils.kiro.application.addon.desktop.tray.TrayEntry

/**
 * The extension point through which other addons add entries to the menu of the tray, in the order of their extensions
 * and live as they are loaded and unloaded. Where they show is decided by
 * [com.davils.kiro.application.addon.desktop.tray.TrayMenuScope.contributions].
 *
 * @since 1.0.0
 */
public val TrayEntries: ExtensionPoint<TrayEntry> = extensionPoint(name = "kiro.desktop.tray-entries")
