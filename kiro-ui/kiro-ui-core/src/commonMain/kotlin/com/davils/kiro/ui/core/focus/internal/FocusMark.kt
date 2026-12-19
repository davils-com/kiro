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

package com.davils.kiro.ui.core.focus.internal

internal class FocusMark(val key: String, val index: Int, val count: Int) {
    override fun toString(): String = "FocusMark(index=$index, count=$count)"

    companion object {
        private const val SIZE: Int = 3

        fun of(saved: Any): FocusMark? {
            val parts = (saved as? List<*>)?.takeIf { found -> found.size == SIZE }.orEmpty()
            val key = parts.firstOrNull() as? String
            val [index, count] = parts.filterIsInstance<Int>().takeIf { found -> found.size == 2 } ?: return null
            return key?.let { name -> FocusMark(key = name, index = index, count = count) }
        }
    }
}
