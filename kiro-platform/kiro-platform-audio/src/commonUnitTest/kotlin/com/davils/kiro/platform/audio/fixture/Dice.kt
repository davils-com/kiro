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

package com.davils.kiro.platform.audio.fixture

internal class Dice(seed: Int) {
    private var state = seed.toLong()

    fun next(until: Int): Int {
        state = state * FACTOR + STEP and MASK
        return ((state ushr SHIFT) % until).toInt()
    }

    private companion object {
        const val FACTOR: Long = 0x5DEECE66DL
        const val STEP: Long = 0xBL
        const val MASK: Long = (1L shl 48) - 1
        const val SHIFT: Int = 17
    }
}
