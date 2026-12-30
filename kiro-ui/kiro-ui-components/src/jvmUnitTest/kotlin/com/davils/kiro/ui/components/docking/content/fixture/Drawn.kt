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
package com.davils.kiro.ui.components.docking.content.fixture

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import com.davils.kiro.ui.components.docking.content.KeptViews

private const val VIEW: String = "Alpha"

internal class Drawn(private val views: KeptViews, private val owner: String, private val start: Int) {
    val counts: MutableList<Int> = mutableListOf()
    val shown: MutableState<Boolean> = mutableStateOf(true)

    @Composable
    fun Area() {
        val content = remember { movableContentOf { views.Kept(view = VIEW, owner = owner) { Count() } } }
        DisposableEffect(owner) { onDispose { views.leave(owner) } }
        if (shown.value) content()
    }

    @Composable
    private fun Count() {
        val count = rememberSaveable { mutableIntStateOf(start) }
        SideEffect { counts += count.intValue }
    }
}
