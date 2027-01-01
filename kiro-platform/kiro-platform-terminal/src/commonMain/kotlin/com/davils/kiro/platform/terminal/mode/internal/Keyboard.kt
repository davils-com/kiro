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

package com.davils.kiro.platform.terminal.mode.internal

private const val MOST: Int = 16

private const val KNOWN: Int = 31

private const val MOST_OTHER_KEYS: Int = 2

private const val ADD: Int = 2

private const val REMOVE: Int = 3

internal class Keyboard {
    private val stack: ArrayDeque<Int> = ArrayDeque()

    var flags: Int = 0
        private set

    var otherKeys: Int = 0
        set(value) {
            field = value.coerceIn(minimumValue = 0, maximumValue = MOST_OTHER_KEYS)
        }

    fun push(flags: Int) {
        if (stack.size == MOST) stack.removeFirst()
        stack.addLast(this.flags)
        this.flags = flags and KNOWN
    }

    fun pop(count: Int) {
        repeat(count.coerceAtMost(MOST)) { flags = stack.removeLastOrNull() ?: 0 }
    }

    fun change(flags: Int, how: Int) {
        val known = flags and KNOWN
        when (how) {
            1 -> this.flags = known
            ADD -> this.flags = this.flags or known
            REMOVE -> this.flags = this.flags and known.inv()
        }
    }

    fun reset() {
        stack.clear()
        flags = 0
        otherKeys = 0
    }
}
