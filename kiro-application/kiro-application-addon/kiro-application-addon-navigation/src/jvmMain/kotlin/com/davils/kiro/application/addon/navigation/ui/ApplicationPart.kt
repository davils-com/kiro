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

package com.davils.kiro.application.addon.navigation.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.ApplicationScope

/**
 * Something an application shows next to its windows, such as a tray; the extension an addon hands [ApplicationParts].
 *
 * It shows from the moment the application runs until its shutdown ended, also while no window is open, or until its
 * addon is unloaded. `exitApplication()` of its scope shuts the application down in order.
 *
 * @since 1.0.0
 */
public fun interface ApplicationPart {
    /**
     * Shows the part, with the theme of the application.
     *
     * @param session the application on the desktop.
     * @since 1.0.0
     */
    @Composable
    public fun ApplicationScope.Content(session: DesktopSession)
}
