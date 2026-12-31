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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.davils.kiro.ui.components.primitive.item.HoverPlace
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.ItemPlace

@Stable
internal class MenubarPlaces {
    private val opened = ItemPlace()
    private val held = ItemPlace()
    private val hovered = HoverPlace()
    private var place: Offset? = null

    var open: Int? by opened::index

    var focused: Int? by held::index

    val pointed: Int? get() = hovered.index

    var isHoverShown: Boolean by mutableStateOf(true)

    fun bind(keys: List<ItemKey>, menus: List<MenubarMenu>) {
        listOf(opened, held).forEach { item ->
            item.bind(keys = keys, isKept = { index -> menus[index].isEnabled })
        }
        hovered.bind(keys)
    }

    fun focus(index: Int, isFocused: Boolean) {
        held.take(index = index, isTaken = isFocused)
    }

    fun point(index: Int, isOver: Boolean) {
        hovered.point(index = index, isOver = isOver)
    }

    fun track(point: Offset): Boolean {
        val before = pointed
        if (point != place) isHoverShown = true
        place = point
        hovered.track(point)
        return pointed != before
    }
}
