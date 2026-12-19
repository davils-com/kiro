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

package com.davils.kiro.application.addon.desktop.splash

import androidx.compose.runtime.Immutable
import com.davils.kiro.ui.window.splash.Splash

/**
 * The start of an application, as the content of a splash screen shows it.
 *
 * Immutable.
 *
 * @property splash the texts, the steps, the progress and, once the start failed, its failure.
 * @property onClose shuts the application down, also in the middle of its start; the content calls it when the user
 *   closes the splash screen.
 * @since 1.0.0
 */
@Immutable
public class SplashStart(public val splash: Splash, public val onClose: () -> Unit = {}) {
    /**
     * Shows the number of steps and whether the start failed.
     *
     * @return the start as text.
     * @since 1.0.0
     */
    override fun toString(): String = "SplashStart(steps=${splash.steps.size}, isFailed=${splash.isFailed})"
}
