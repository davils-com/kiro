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

import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope

/**
 * The validated description of an application, as [ApplicationBuilder] assembles it.
 *
 * Immutable and thread-safe.
 *
 * @property isLogged whether a logging is enabled; without one the application writes no log.
 * @property isBound whether the application is tied to its process; without a tie it touches nothing outside of itself.
 * @since 1.0.0
 */
public class ApplicationConfiguration internal constructor(
    public val isLogged: Boolean,
    public val isBound: Boolean,
) : Validatable {
    override fun ValidationScope.validate(): Unit = Unit

    /**
     * Shows whether a logging is enabled and whether the application is tied to its process.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "ApplicationConfiguration(isLogged=$isLogged, isBound=$isBound)"
}
