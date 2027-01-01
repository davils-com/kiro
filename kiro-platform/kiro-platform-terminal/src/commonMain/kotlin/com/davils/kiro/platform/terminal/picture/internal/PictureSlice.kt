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

package com.davils.kiro.platform.terminal.picture.internal

internal class PictureSlice(val placement: Placement, val index: Int, val from: Int, val to: Int) {
    fun without(from: Int, to: Int): List<PictureSlice> {
        val isApart = to <= this.from || from >= this.to
        if (isApart || !placement.isCovered) return listOf(this)
        val parts = listOf(part(from = this.from, to = from), part(from = to, to = this.to))
        return parts.filter { part -> part.from < part.to }
    }

    fun holds(column: Int): Boolean = column in from until to

    private fun part(from: Int, to: Int): PictureSlice =
        PictureSlice(placement = placement, index = index, from = from, to = to)
}
