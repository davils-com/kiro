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

package com.davils.kiro.ui.components.primitive.roving

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import com.davils.kiro.ui.components.primitive.item.ItemKey
import com.davils.kiro.ui.components.primitive.item.ItemPlace
import com.davils.kiro.ui.components.primitive.item.itemKeysOf
import com.davils.kiro.ui.components.primitive.item.rememberPerItem

private const val NOWHERE: Int = -1

@Stable
internal class RovingFocus {
    private val reached = ItemPlace()
    private val asked = ItemPlace()
    private val rest = ItemPlace()
    private val touched = ItemPlace()
    private var holder: ItemKey? = null
    private var shown: Int = NOWHERE
    private var requesters: List<FocusRequester> = emptyList()

    var keys: List<ItemKey> = emptyList()
        private set

    val focused: Int get() = reached.index ?: NOWHERE

    val pending: Int get() = asked.index ?: NOWHERE

    val stop: Int get() = rest.index ?: NOWHERE

    val pressed: Int get() = touched.index ?: NOWHERE

    fun bind(keys: List<ItemKey>, requesters: List<FocusRequester>) {
        this.keys = keys
        this.requesters = requesters
        listOf(reached, asked, rest, touched).forEach { place -> place.bind(keys) }
    }

    fun ask(index: Int) {
        asked.index = index
    }

    fun moveTo(index: Int) {
        rest.index = index
        asked.index = index
    }

    fun press(index: Int) {
        touched.index = index
        rest.index = index
    }

    fun item(index: Int): Modifier {
        val key = keys[index]
        return Modifier
            .focusRequester(requesters[index])
            .onFocusChanged { focus -> follow(key = key, isHeld = focus.hasFocus) }
    }

    fun settle(stop: Int) {
        if (pending != stop || stop !in requesters.indices) return
        requesters[stop].requestFocus()
        asked.index = null
    }

    fun show(stop: Int) {
        shown = stop
        if (pressed != stop) touched.index = null
    }

    private fun follow(key: ItemKey, isHeld: Boolean) {
        if (isHeld) reach(key)
        val isLeft = !isHeld && holder == key
        if (!isLeft) return
        holder = null
        if (pending != shown) asked.index = null
    }

    private fun reach(key: ItemKey) {
        holder = key
        reached.index = keys.indexOf(key)
        rest.index = reached.index
    }
}

@Composable
internal fun rememberRovingFocus(values: List<Any?>): RovingFocus {
    val keys = itemKeysOf(values)
    val requesters = rememberPerItem(keys) { FocusRequester() }
    val roving = remember { RovingFocus() }
    roving.bind(keys = keys, requesters = requesters)
    return roving
}

@Composable
internal fun RovingFocusEffect(roving: RovingFocus, stop: Int) {
    roving.show(stop)
    LaunchedEffect(key1 = roving.pending, key2 = stop) { roving.settle(stop) }
}

internal fun rovingStop(preferred: Int, isEnabled: List<Boolean>): Int {
    if (isEnabled.getOrNull(preferred) == true) return preferred
    return isEnabled.indexOf(element = true)
}
