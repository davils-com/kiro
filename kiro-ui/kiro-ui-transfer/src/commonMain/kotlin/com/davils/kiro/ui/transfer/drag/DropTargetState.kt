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

package com.davils.kiro.ui.transfer.drag

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.davils.kiro.ui.transfer.content.TransferKind

/**
 * What a drop target shows while a content is dragged, filled by [dropTarget].
 *
 * @since 1.0.0
 */
@Stable
public class DropTargetState {
    /**
     * The forms of the content that is dragged over the window, as long as the target takes it; empty otherwise.
     *
     * @since 1.0.0
     */
    public var kinds: Set<TransferKind> by mutableStateOf(emptySet())
        private set

    /**
     * Whether a content the target takes is dragged over its window, so that the target can show itself.
     *
     * @since 1.0.0
     */
    public var isActive: Boolean by mutableStateOf(false)
        private set

    /**
     * Whether that content is over the target, so that it would be dropped there.
     *
     * @since 1.0.0
     */
    public var isOver: Boolean by mutableStateOf(false)
        private set

    internal fun begin(kinds: Set<TransferKind>) {
        this.kinds = kinds
        isActive = true
    }

    internal fun enter() {
        isOver = true
    }

    internal fun leave() {
        isOver = false
    }

    internal fun end() {
        kinds = emptySet()
        isActive = false
        isOver = false
    }

    override fun toString(): String = "DropTargetState(isActive=$isActive, isOver=$isOver)"
}

/**
 * Creates a [DropTargetState] that is remembered across compositions.
 *
 * @return the remembered state.
 * @since 1.0.0
 */
@Composable
public fun rememberDropTargetState(): DropTargetState = remember { DropTargetState() }
