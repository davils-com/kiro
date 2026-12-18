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

package com.davils.kiro.application.addon.navigation.outlet.internal

internal enum class StackOperation {
    None,

    Push,

    Pop,

    Replace,

    Reset,
    ;

    companion object {
        fun <T> of(previous: List<T>, next: List<T>): StackOperation {
            val before = previous.lastOrNull()
            val after = next.lastOrNull()
            val isStill = before == null || after == null || before == after
            val isSameBase = previous.dropLast(1) == next.dropLast(1)
            val candidates = listOf(
                None to isStill,
                Pop to (after in previous),
                Push to (before in next),
                Replace to isSameBase,
            )
            val found = candidates.firstOrNull { [_, applies] -> applies }
            return found?.first ?: Reset
        }
    }
}
