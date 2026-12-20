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

package com.davils.kiro.ui.window.accessibility

import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kiro.ui.window.accessibility.linux.internal.PortalPreferences
import com.davils.kiro.ui.window.accessibility.macos.internal.MacosPreferences
import com.davils.kiro.ui.window.accessibility.windows.internal.WindowsPreferences
import kotlinx.coroutines.flow.flowOf

/**
 * Reads what a person asked a desktop system for: a strong contrast, less motion and larger texts.
 *
 * | System | Contrast | Motion | Size of texts |
 * |---|---|---|---|
 * | macOS | Increase contrast | Reduce motion | not offered to applications |
 * | Windows | Contrast themes, with their colors | Animation effects | Text size |
 * | Linux | the settings portal, GNOME | the settings portal, GNOME | GNOME |
 *
 * macOS and the size of the texts on Windows need native access, which the option `--enable-native-access=ALL-UNNAMED`
 * of the Java runtime grants.
 *
 * @since 1.0.0
 */
public object SystemPreferences {
    /**
     * The preferences of the system this application runs on.
     *
     * @since 1.0.0
     */
    public val Current: PreferenceSource = sourceOf(DesktopPlatform.current())

    internal fun sourceOf(platform: DesktopPlatform): PreferenceSource = when (platform) {
        DesktopPlatform.Linux -> PortalPreferences()
        DesktopPlatform.MacOs -> MacosPreferences()
        DesktopPlatform.Windows -> WindowsPreferences()
        DesktopPlatform.Other -> PreferenceSource { flowOf(null) }
    }
}
