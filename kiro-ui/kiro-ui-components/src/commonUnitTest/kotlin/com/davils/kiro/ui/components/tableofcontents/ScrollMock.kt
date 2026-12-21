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

package com.davils.kiro.ui.components.tableofcontents

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue

internal class ScrollMock(private val limit: Float = Float.MAX_VALUE) : TableOfContentsScroll {
    private val asked = mutableListOf<Float>()

    val jumps: List<Float> get() = asked.toList()

    override var offset: Float by mutableFloatStateOf(0f)

    override suspend fun scrollTo(offset: Float) {
        asked += offset
        this.offset = offset.coerceAtMost(maximumValue = limit)
    }
}
