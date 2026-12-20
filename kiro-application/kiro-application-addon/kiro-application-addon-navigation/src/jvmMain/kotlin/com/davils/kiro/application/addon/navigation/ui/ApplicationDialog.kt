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
 * A window an application may open at any time, also while it starts, such as one that asks for a passphrase; the
 * extension an addon hands [ApplicationDialogs].
 *
 * It is there from before the first addon starts until the shutdown ended, and shows a window only while it needs one.
 *
 * @since 1.0.0
 */
public fun interface ApplicationDialog {
    /**
     * Shows the window while it is needed, with the theme of the application.
     *
     * @since 1.0.0
     */
    @Composable
    public fun ApplicationScope.Content()
}
