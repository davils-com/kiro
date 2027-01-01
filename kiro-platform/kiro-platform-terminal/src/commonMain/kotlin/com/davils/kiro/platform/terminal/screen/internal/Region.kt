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

package com.davils.kiro.platform.terminal.screen.internal

internal class Region(val top: Int, val bottom: Int, val left: Int, val right: Int) {
    val height: Int get() = bottom - top

    val width: Int get() = right - left

    fun holds(x: Int, y: Int): Boolean = y in top until bottom && x in left until right

    companion object {
        fun full(columns: Int, rows: Int): Region = Region(top = 0, bottom = rows, left = 0, right = columns)
    }
}
