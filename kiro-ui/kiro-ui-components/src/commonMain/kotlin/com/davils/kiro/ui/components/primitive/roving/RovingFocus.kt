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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged

@Stable
internal class RovingFocus(count: Int) {
    private val requesters: List<FocusRequester> = List(count) { FocusRequester() }

    var focused: Int by mutableIntStateOf(-1)
        private set

    var pending: Int by mutableIntStateOf(-1)
        private set

    var stop: Int by mutableIntStateOf(-1)
        private set

    fun ask(index: Int) {
        pending = index
    }

    fun moveTo(index: Int) {
        stop = index
        pending = index
    }

    fun item(index: Int): Modifier = Modifier
        .focusRequester(requesters[index])
        .onFocusChanged { focus -> if (focus.hasFocus) reach(index) }

    fun settle(stop: Int) {
        if (pending != stop || stop !in requesters.indices) return
        requesters[stop].requestFocus()
        pending = -1
    }

    private fun reach(index: Int) {
        focused = index
        stop = index
    }
}

@Composable
internal fun rememberRovingFocus(count: Int): RovingFocus = remember(count) { RovingFocus(count) }

@Composable
internal fun RovingFocusEffect(roving: RovingFocus, stop: Int) {
    LaunchedEffect(key1 = roving.pending, key2 = stop) { roving.settle(stop) }
}

internal fun rovingStop(preferred: Int, isEnabled: List<Boolean>): Int {
    if (isEnabled.getOrNull(preferred) == true) return preferred
    return isEnabled.indexOf(element = true)
}
