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

package com.davils.kiro.translation.core.format.internal

internal class DayPeriod(val name: String, private val from: Int, private val before: Int) {
    fun contains(minute: Int): Boolean {
        if (from <= before) return minute in from..<before
        return minute >= from || minute < before
    }

    companion object {
        fun parse(text: String): DayPeriod {
            val (name, from, before) = text.split(':', limit = 3)
            return DayPeriod(name = name, from = from.toInt(), before = before.toInt())
        }
    }
}
