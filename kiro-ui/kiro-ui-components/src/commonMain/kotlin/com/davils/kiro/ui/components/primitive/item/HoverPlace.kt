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

package com.davils.kiro.ui.components.primitive.item

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.components.menu.intent.MenuPointer

@Stable
internal class HoverPlace {
    private val under = ItemPlace()
    private val taken = ItemPlace()
    private val pointer = MenuPointer()
    private var keys: List<ItemKey> = emptyList()

    val index: Int? get() = taken.index

    fun bind(keys: List<ItemKey>) {
        if (this.keys.isNotEmpty() && this.keys != keys) pointer.rest()
        this.keys = keys
        under.bind(keys)
        taken.bind(keys)
    }

    fun point(index: Int, isOver: Boolean) {
        under.take(index = index, isTaken = isOver)
        if (!pointer.isResting) taken.take(index = index, isTaken = isOver)
    }

    fun track(point: Offset) {
        val hasRested = pointer.isResting
        pointer.moveTo(point = point, isOverSub = false)
        if (hasRested && !pointer.isResting) taken.index = under.index
    }
}
