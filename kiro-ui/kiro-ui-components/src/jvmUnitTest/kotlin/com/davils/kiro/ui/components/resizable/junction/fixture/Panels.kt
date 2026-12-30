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

package com.davils.kiro.ui.components.resizable.junction.fixture

import com.davils.kiro.ui.components.resizable.ResizableState
import kotlin.math.abs

private const val HALF: Float = 50f
private const val FULL: Float = 100f
private const val EXACT: Float = 0.3f

internal class Panels(right: Float) {
    val columns: ResizableState = ResizableState(listOf(HALF, HALF))
    val left: ResizableState = ResizableState(listOf(HALF, HALF))
    val right: ResizableState = ResizableState(listOf(right, FULL - right))

    val isLevel: Boolean get() = abs(left.sizes.first() - right.sizes.first()) < EXACT
}
