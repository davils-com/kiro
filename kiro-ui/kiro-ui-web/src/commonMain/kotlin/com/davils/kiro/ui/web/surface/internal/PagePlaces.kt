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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember

@Stable
internal class PagePlaces {
    private val places = mutableStateListOf<Any>()

    fun enter(place: Any) {
        places += place
    }

    fun leave(place: Any): Boolean {
        places -= place
        return places.isEmpty()
    }

    fun hasPage(place: Any): Boolean = places.lastOrNull() === place

    @Composable
    fun hasPageHere(onEmpty: () -> Unit): Boolean {
        val place = remember(this) { Any() }
        DisposableEffect(key1 = this, key2 = place) {
            enter(place)
            onDispose { if (leave(place)) onEmpty() }
        }
        return hasPage(place)
    }
}
