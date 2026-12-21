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

package com.davils.kiro.ui.ai.messagebranch

internal class BranchCursor(val count: Int, selected: Int) {
    val selected: Int = selected.coerceIn(minimumValue = 0, maximumValue = (count - 1).coerceAtLeast(0))

    val hasPrevious: Boolean
        get() = selected > 0

    val hasNext: Boolean
        get() = selected < count - 1

    val isShown: Boolean
        get() = count > 1

    fun previous(): Int = (selected - 1).coerceAtLeast(0)

    fun next(): Int = (selected + 1).coerceAtMost(count - 1)
}
