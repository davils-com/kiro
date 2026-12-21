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

package com.davils.kiro.ui.components.toggletooltip

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Whether the note of a [ToggleTooltip] is open.
 *
 * @param isInitiallyOpen whether the note is open at first.
 * @since 1.0.0
 */
@Stable
public class ToggleTooltipState(isInitiallyOpen: Boolean = false) {
    /**
     * Whether the note is shown.
     *
     * @since 1.0.0
     */
    public var isOpen: Boolean by mutableStateOf(isInitiallyOpen)

    /**
     * Opens a closed note and closes an open one.
     *
     * @since 1.0.0
     */
    public fun toggle() {
        isOpen = !isOpen
    }

    /**
     * Closes the note.
     *
     * @since 1.0.0
     */
    public fun close() {
        isOpen = false
    }

    override fun toString(): String = "ToggleTooltipState(isOpen=$isOpen)"
}

/**
 * Remembers the [ToggleTooltipState] of a [ToggleTooltip].
 *
 * @param isInitiallyOpen whether the note is open at first.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberToggleTooltipState(isInitiallyOpen: Boolean = false): ToggleTooltipState =
    remember { ToggleTooltipState(isInitiallyOpen = isInitiallyOpen) }
