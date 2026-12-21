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

package com.davils.kiro.ui.code.disclosure

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Whether one part of a developer view is shown, such as the files of a commit or the console of a web preview.
 *
 * @param isInitiallyExpanded whether the part is shown at first.
 * @since 1.0.0
 */
@Stable
public class DisclosureState(isInitiallyExpanded: Boolean = false) {
    /**
     * Whether the part is shown.
     *
     * @since 1.0.0
     */
    public var isExpanded: Boolean by mutableStateOf(isInitiallyExpanded)

    /**
     * Shows the part if it is hidden and hides it if it is shown.
     *
     * @since 1.0.0
     */
    public fun toggle() {
        isExpanded = !isExpanded
    }

    override fun toString(): String = "DisclosureState(isExpanded=$isExpanded)"
}

/**
 * Remembers whether one part of a developer view is shown.
 *
 * @param isInitiallyExpanded whether the part is shown at first.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberDisclosureState(isInitiallyExpanded: Boolean = false): DisclosureState =
    remember { DisclosureState(isInitiallyExpanded = isInitiallyExpanded) }
