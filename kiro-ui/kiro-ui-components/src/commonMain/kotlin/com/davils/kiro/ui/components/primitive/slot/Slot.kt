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

package com.davils.kiro.ui.components.primitive.slot

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.rememberUpdatedState

@Stable
internal class Slot<T : Any> {
    private val holders: MutableList<State<T>> = mutableStateListOf()

    val all: List<T> get() = holders.map { holder -> holder.value }

    val current: T? get() = holders.lastOrNull()?.value

    val isTaken: Boolean get() = holders.isNotEmpty()

    fun take(holder: State<T>) {
        val _ = holders.add(holder)
    }

    fun leave(holder: State<T>) {
        val _ = holders.remove(holder)
    }

    override fun toString(): String = "Slot(holders=${holders.size})"
}

@Composable
internal fun <T : Any> Held(slot: Slot<T>?, value: T) {
    val holder = rememberUpdatedState(value)
    DisposableEffect(slot, holder) {
        slot?.take(holder)
        onDispose { slot?.leave(holder) }
    }
}
