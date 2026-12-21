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

package com.davils.kiro.ui.code.sandbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Whether a [Sandbox] shows its code and its output, and which of the two tabs is selected.
 *
 * @param isInitiallyExpanded whether the code and the output are shown at first.
 * @param initialTab the tab that is selected at first.
 * @since 1.0.0
 */
@Stable
public class SandboxState(isInitiallyExpanded: Boolean = true, initialTab: SandboxTab = SandboxTab.Code) {
    /**
     * Whether the code and the output are shown.
     *
     * @since 1.0.0
     */
    public var isExpanded: Boolean by mutableStateOf(isInitiallyExpanded)

    /**
     * The selected tab.
     *
     * @since 1.0.0
     */
    public var tab: SandboxTab by mutableStateOf(initialTab)

    override fun toString(): String = "SandboxState(isExpanded=$isExpanded, tab=$tab)"
}

/**
 * Remembers a [SandboxState] across recompositions.
 *
 * @param isInitiallyExpanded whether the code and the output are shown at first.
 * @param initialTab the tab that is selected at first.
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberSandboxState(
    isInitiallyExpanded: Boolean = true,
    initialTab: SandboxTab = SandboxTab.Code,
): SandboxState = remember { SandboxState(isInitiallyExpanded = isInitiallyExpanded, initialTab = initialTab) }
