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

package com.davils.kiro.ui.code.environment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Which values of [EnvironmentVariables] are shown. It keeps the names of the variables and never a value.
 *
 * @param isAllInitiallyShown whether every value is shown at first.
 * @since 1.0.0
 */
@Stable
public class EnvironmentVisibility(isAllInitiallyShown: Boolean = false) {
    /**
     * Whether every value is shown, whatever [shown] holds.
     *
     * @since 1.0.0
     */
    public var isAllShown: Boolean by mutableStateOf(isAllInitiallyShown)

    /**
     * The names of the variables whose values are shown one by one.
     *
     * @since 1.0.0
     */
    public var shown: Set<String> by mutableStateOf(emptySet())

    /**
     * Returns whether the value of a variable is shown.
     *
     * @param name the name of the variable.
     * @return whether its value is shown.
     * @since 1.0.0
     */
    public fun isShown(name: String): Boolean = isAllShown || name in shown

    /**
     * Shows the value of a variable if it is hidden and hides it if it is shown by itself.
     *
     * @param name the name of the variable.
     * @since 1.0.0
     */
    public fun toggle(name: String) {
        shown = (shown - name).takeIf { name in shown } ?: shown + name
    }

    override fun toString(): String = "EnvironmentVisibility(isAllShown=$isAllShown, shown=${shown.size})"
}

/**
 * Remembers which values of [EnvironmentVariables] are shown, none by default.
 *
 * @param isAllInitiallyShown whether every value is shown at first.
 * @return the remembered visibility.
 * @since 1.0.0
 */
@Composable
public fun rememberEnvironmentVisibility(isAllInitiallyShown: Boolean = false): EnvironmentVisibility =
    remember { EnvironmentVisibility(isAllInitiallyShown = isAllInitiallyShown) }
