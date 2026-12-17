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

package com.davils.kiro.application.core

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * The limits of an application, checked before any work that grows with them.
 *
 * @since 1.0.0
 */
public object Limits {
    /**
     * The longest name of an application.
     *
     * @since 1.0.0
     */
    public const val MAX_APPLICATION_NAME_LENGTH: Int = 63

    /**
     * The longest version of an application.
     *
     * @since 1.0.0
     */
    public const val MAX_VERSION_LENGTH: Int = 128

    /**
     * The longest name of a plugin.
     *
     * @since 1.0.0
     */
    public const val MAX_PLUGIN_NAME_LENGTH: Int = 63

    /**
     * The most plugins one application installs.
     *
     * @since 1.0.0
     */
    public const val MAX_PLUGINS: Int = 256

    /**
     * The most contributions all plugins of one application make under one key.
     *
     * @since 1.0.0
     */
    public const val MAX_CONTRIBUTIONS_PER_KEY: Int = 4_096

    /**
     * The longest timeout of a phase of the start of a plugin.
     *
     * @since 1.0.0
     */
    public val MAX_TIMEOUT: Duration = 10.minutes
}
