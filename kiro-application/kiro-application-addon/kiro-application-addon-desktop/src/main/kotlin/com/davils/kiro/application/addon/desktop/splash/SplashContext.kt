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

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

/**
 * What the controller of a splash screen gets: the start it shows and a scope that ends with the splash screen.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface SplashContext {
    /**
     * The start of the application as it is now, and every later step of it.
     *
     * @since 1.0.0
     */
    public val start: StateFlow<SplashStart>

    /**
     * A scope that is cancelled when the splash screen closes.
     *
     * @since 1.0.0
     */
    public val scope: CoroutineScope
}
