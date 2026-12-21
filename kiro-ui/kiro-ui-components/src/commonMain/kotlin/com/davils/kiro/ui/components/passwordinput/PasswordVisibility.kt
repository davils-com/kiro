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

package com.davils.kiro.ui.components.passwordinput

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Whether a [PasswordInput] shows what was typed.
 *
 * @param isInitiallyVisible whether the password is shown at first.
 * @since 1.0.0
 */
@Stable
public class PasswordVisibility(isInitiallyVisible: Boolean = false) {
    /**
     * Whether the password is shown as text; `false` hides every character.
     *
     * @since 1.0.0
     */
    public var isVisible: Boolean by mutableStateOf(isInitiallyVisible)

    /**
     * Shows a hidden password and hides a shown one.
     *
     * @since 1.0.0
     */
    public fun toggle() {
        isVisible = !isVisible
    }

    override fun toString(): String = "PasswordVisibility(isVisible=$isVisible)"
}

/**
 * Remembers the [PasswordVisibility] of a [PasswordInput].
 *
 * @param isInitiallyVisible whether the password is shown at first.
 * @return the remembered visibility.
 * @since 1.0.0
 */
@Composable
public fun rememberPasswordVisibility(isInitiallyVisible: Boolean = false): PasswordVisibility =
    remember { PasswordVisibility(isInitiallyVisible = isInitiallyVisible) }
