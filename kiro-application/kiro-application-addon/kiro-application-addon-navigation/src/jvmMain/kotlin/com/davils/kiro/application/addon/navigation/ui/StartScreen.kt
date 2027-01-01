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
import com.davils.kaddon.core.addon.AddonId
import kotlin.time.Duration

/**
 * What an application shows while it starts, such as a splash screen; the extension an addon hands [StartScreens].
 *
 * It shows before the first addon starts and leaves once the first window drew itself, so nothing flickers between the
 * two. When the start fails it stays until [ApplicationStart.onClose] is called.
 *
 * @since 1.0.0
 */
public interface StartScreen {
    /**
     * How long the screen shows at least, also when the application starts faster.
     *
     * @since 1.0.0
     */
    public val minimumDuration: Duration

    /**
     * How long the screen goes on undisturbed once the addons run, before the windows are built behind it.
     *
     * Building the first window holds the interface up for a moment, and an animation of the screen with it. A screen
     * that moves asks for the time until it is at rest. The windows are built at once by default.
     *
     * @since 1.0.0
     */
    public val settleDuration: Duration get() = Duration.ZERO

    /**
     * How the screen takes the appearance of the application; it follows it by default.
     *
     * @since 1.0.0
     */
    public val look: StartLook get() = StartLook.Live

    /**
     * The addons the screen names, such as those it shows as steps. An application that does not install one of them
     * is refused.
     *
     * @since 1.0.0
     */
    public val addons: Set<AddonId>

    /**
     * Shows the start, with the theme of the application.
     *
     * @param start how far the start is.
     * @since 1.0.0
     */
    @Composable
    public fun ApplicationScope.Content(start: ApplicationStart)
}
