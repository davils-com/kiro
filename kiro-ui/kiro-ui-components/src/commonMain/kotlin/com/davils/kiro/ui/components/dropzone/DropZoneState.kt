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

package com.davils.kiro.ui.components.dropzone

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.transfer.drag.DropTargetState

/**
 * The state of a [DropZone].
 *
 * @property target what the area shows while a content is dragged.
 * @since 1.0.0
 */
@Stable
public class DropZoneState(public val target: DropTargetState = DropTargetState()) {
    internal var refusals: Int by mutableIntStateOf(0)
        private set

    /**
     * Lets the area show for a moment that it did not take a content, such as after the application found that a file
     * it took is not valid.
     *
     * @since 1.0.0
     */
    public fun refuse() {
        refusals++
    }

    internal fun settle() {
        refusals = 0
    }
}

/**
 * Creates a [DropZoneState] that is remembered across compositions.
 *
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberDropZoneState(): DropZoneState = remember { DropZoneState() }
